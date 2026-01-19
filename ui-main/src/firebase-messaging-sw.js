importScripts('https://www.gstatic.com/firebasejs/9.0.0/firebase-app-compat.js');
importScripts('https://www.gstatic.com/firebasejs/9.0.0/firebase-messaging-compat.js');
// Initialize the Firebase app in the service worker by passing the messagingSenderId.
firebase.initializeApp({
  apiKey: "AIzaSyDu1pg-k_HnJO1h6ZRQwi6jGr7zXyMdRIM",
  authDomain: "menteno-305c2.firebaseapp.com",
  projectId: "menteno-305c2",
  storageBucket: "menteno-305c2.appspot.com",
  messagingSenderId: "68019123290",
  appId: "1:68019123290:web:2a0ea6c9dbaf640cc95463"
});
// Retrieve an instance of Firebase Messaging so that it can handle background messages.


const messaging = firebase.messaging();
