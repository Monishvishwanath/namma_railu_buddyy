/**
 * firebase-integration.js
 * ════════════════════════════════════════════════════════════════
 * Namma-Railu Buddy · Firebase Firestore real-time integration
 * Handles Platform Ping crowdsourcing with live vote counts.
 *
 * HOW TO USE:
 *   1. Create project at https://console.firebase.google.com
 *   2. Enable Firestore (Native mode) in the console
 *   3. Paste your firebaseConfig below
 *   4. Add this <script type="module"> block in index.html
 *      before </body>, AFTER the existing <script> block
 * ════════════════════════════════════════════════════════════════
 */

import { initializeApp }
  from "https://www.gstatic.com/firebasejs/10.12.0/firebase-app.js";
import {
  getFirestore, collection, addDoc, getDocs, doc,
  updateDoc, onSnapshot, query, orderBy, where,
  increment, serverTimestamp, getDoc
} from "https://www.gstatic.com/firebasejs/10.12.0/firebase-firestore.js";

// ── 1. REPLACE with your Firebase project config ─────────────────
const firebaseConfig = {
  apiKey:            "YOUR_API_KEY",
  authDomain:        "YOUR_PROJECT.firebaseapp.com",
  projectId:         "YOUR_PROJECT_ID",
  storageBucket:     "YOUR_PROJECT.appspot.com",
  messagingSenderId: "YOUR_SENDER_ID",
  appId:             "YOUR_APP_ID",
};

const app = initializeApp(firebaseConfig);
const db  = getFirestore(app);

// ── 2. Generate anonymous user ID (persisted in localStorage) ────
const USER_ID = localStorage.getItem('namma_uid') || (() => {
  const id = 'user_' + Math.random().toString(36).slice(2);
  localStorage.setItem('namma_uid', id);
  return id;
})();

// ── 3. REALTIME listener for active Platform Pings ───────────────
/**
 * Listens for active pings and updates the UI in real-time.
 * Called once at app init. Replaces the static state.pings array.
 */
export function listenPlatformPings() {
  const q = query(
    collection(db, 'platformPings'),
    where('active', '==', true),
    orderBy('votes', 'desc')
  );
  onSnapshot(q, (snap) => {
    state.pings = snap.docs.map(d => {
      const data = d.data();
      return {
        id:        d.id,
        trainNum:  data.trainNum,
        trainName: data.trainName,
        platform:  data.platform,
        votes:     data.votes,
        time:      data.time,
        voted:     data.votedBy?.includes(USER_ID) ?? false,
      };
    });
    renderPings();
  });
}

// ── 4. SUBMIT a new Platform Ping ────────────────────────────────
export async function submitPingToFirestore(trainNum, trainName, platform) {
  // Check if a ping for this train already exists today
  const today = new Date().toDateString();
  const q = query(
    collection(db, 'platformPings'),
    where('trainNum', '==', trainNum),
    where('dateStr',  '==', today),
  );
  const existing = await getDocs(q);
  if (!existing.empty) {
    // Upvote the existing ping instead
    const docRef = existing.docs[0].ref;
    await updateDoc(docRef, {
      votes:   increment(1),
      votedBy: arrayUnion(USER_ID),
    });
    return existing.docs[0].id;
  }
  // Create new ping
  const ref = await addDoc(collection(db, 'platformPings'), {
    trainNum,
    trainName,
    platform,
    votes:    1,
    votedBy:  [USER_ID],
    active:   true,
    dateStr:  today,
    time:     new Date().toTimeString().slice(0, 5),
    createdAt: serverTimestamp(),
  });
  return ref.id;
}

// ── 5. CONFIRM (upvote) a Platform Ping ──────────────────────────
export async function confirmPingInFirestore(pingId) {
  const ref = doc(db, 'platformPings', pingId);
  const snap = await getDoc(ref);
  if (!snap.exists()) return;
  const data = snap.data();
  if (data.votedBy?.includes(USER_ID)) {
    console.log('Already voted.');
    return;
  }
  await updateDoc(ref, {
    votes:   increment(1),
    votedBy: arrayUnion(USER_ID),
  });
}

// ── 6. AUTO-EXPIRE old pings after midnight ──────────────────────
/**
 * Firestore TTL rules handle expiry server-side.
 * Add this to Firestore rules or use Cloud Scheduler:
 *   db.collection('platformPings')
 *     .where('dateStr', '!=', today)
 *     .get().then(snap => snap.forEach(d => d.ref.update({active: false})));
 */

// ── 7. HOW TO INTEGRATE into index.html ──────────────────────────
/*
  Replace in index.html's <script> block:

  FIND:    function submitPing() {
  REPLACE the body with:
    import { submitPingToFirestore } from './firebase-integration.js';
    ...
    const id = await submitPingToFirestore(num, trainName, plat);

  FIND:    function votePing(id) {
  REPLACE with:
    import { confirmPingInFirestore } from './firebase-integration.js';
    async function votePing(id) {
      await confirmPingInFirestore(id);
      // onSnapshot listener will auto-refresh UI
    }

  AT BOTTOM (replace renderPings() init call):
    import { listenPlatformPings } from './firebase-integration.js';
    listenPlatformPings();   // replaces renderPings()
*/
