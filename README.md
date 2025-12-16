Scratch Card UI - Android App An interactive scratch card user interface implementation for Android using Jetpack Compose. 
This project demonstrates a fully functional scratch card experience with smooth animations, gesture-based interaction, and a modern Material Design 3 UI. 
Features Interactive scratch card: drag to scratch and reveal rewards 
Three-screen flow: Covered card screen with scratch interaction Revealed offer screen with reward details 
Terms & Conditions bottom sheet Gesture-based scratching: touch and drag to erase the overlay Material Design 3 UI with dark theme Responsive layout that adapts to different screen sizes Smooth state transitions between screens Technologies Used Kotlin Jetpack Compose Material Design 3 Canvas API for scratch effect Gesture detection for touch interactions
How It Works Initial screen: users see a covered scratch card with a congratulatory message 
Scratch interaction: users drag their finger across the card to reveal the hidden content 
Reward reveal: after sufficient scratching, the card automatically reveals the reward offer 
Offer details: users can view reward information and claim the offer 
Terms & Conditions: accessible via a clickable link, displayed in a bottom sheet Project Structure 
ScratchCardScreen.kt - Main composable containing the scratch card UI logic 
MainActivity.kt - Entry point of the application Custom scratch implementation using Canvas and BlendMode.Clear for realistic scratch effect Getting Started Clone the repository
Open the project in Android Studio Sync Gradle dependencies Run the app on an Android device or emulator Requirements Android Studio Hedgehog or later Minimum SDK: 24 (Android 7.0) Target SDK: 34 (Android 14) License This project is open source and available for public use.
