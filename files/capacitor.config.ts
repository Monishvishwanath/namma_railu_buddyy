import { CapacitorConfig } from '@capacitor/cli';

const config: CapacitorConfig = {
  appId:   'com.mindmatrix.nammarailubuddy',
  appName: 'Namma-Railu Buddy',
  webDir:  '.',                     // index.html lives in project root

  server: {
    androidScheme: 'https',
    // Uncomment below for live-reload during development:
    // url: 'http://192.168.x.x:3000',
    // cleartext: true,
  },

  plugins: {
    SplashScreen: {
      launchShowDuration:         2500,
      launchAutoHide:             true,
      backgroundColor:            '#080f1e',   // --dark
      androidSplashResourceName:  'splash',
      showSpinner:                false,
    },
    StatusBar: {
      style:           'DARK',      // light icons on dark background
      backgroundColor: '#080f1e',
    },
    Geolocation: {
      // Permissions declared in AndroidManifest.xml
    },
    LocalNotifications: {
      smallIcon:  'ic_stat_train',
      iconColor:  '#ff7b00',         // signal orange
    },
    Haptics: {
      // Used to vibrate when destination alarm fires
    },
    Preferences: {
      group: 'NammaRailuStore',
    },
  },

  android: {
    buildOptions: {
      releaseType: 'APK',            // Switch to 'AAB' for Play Store upload
    },
    backgroundColor: '#080f1e',
  },
};

export default config;
