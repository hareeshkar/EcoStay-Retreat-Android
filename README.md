# 🌿 EcoStay Retreat

> *A premium Android application for sustainable eco-retreat booking with cinematic UI/UX design*

[![Android](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android)](https://www.android.com/)
[![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg)](https://android-arsenal.com/api?level=24)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

## 📖 Overview

**EcoStay Retreat** is a sophisticated Android application designed for booking eco-friendly accommodations and nature-based activities. Built with Material Design principles and a custom "Deep Earth" aesthetic, the app combines stunning visual design with practical functionality to create an immersive booking experience.

The application features a complete booking system for sustainable retreat accommodations, guided nature activities, and curated eco-experiences, all while maintaining a strong focus on environmental consciousness and minimalist design.

---

## ✨ Key Features

### 🏡 Accommodation Booking
- **Premium Room Selection**: Browse luxury eco-lodges, riverside glamping tents, forest cabins, and treehouse suites
- **Smart Date Selection**: Intuitive date pickers with real-time availability checking
- **Conflict Prevention**: Server-side validation prevents double bookings
- **Rich Descriptions**: Detailed room information with pricing, amenities, and capacity

### 🎯 Activity & Experience Booking
- **Curated Experiences**: Guided mountain hikes, eco-workshops, bird watching tours, and more
- **Time Slot Management**: Book specific dates and times with availability validation
- **Activity Constraints**: Smart time restrictions based on activity type (e.g., bird watching optimal hours)
- **Featured Activities**: Hero card showcasing spotlight experiences

### 👤 User Management
- **Secure Authentication**: Email/password login with encrypted password storage
- **Profile Management**: Editable user profiles with photo upload support
- **Booking History**: View all past and upcoming reservations in one place
- **Session Persistence**: "Remember Me" functionality for seamless return visits

### 🌍 Nature & Sustainability
- **Green Initiatives**: Dedicated section showcasing eco-friendly practices
  - Solar Energy Systems
  - Rainwater Harvesting
  - Organic Food Sourcing
  - Zero-Waste Kitchen
  - Wildlife Conservation
- **Nature Reserves**: Interactive gallery of protected areas and wildlife sanctuaries

### 🔔 Smart Notifications
- **Booking Confirmations**: Instant notifications for successful reservations
- **Activity Reminders**: Scheduled alerts 24 hours before activities
- **System Integration**: Android notification channels with priority levels

---

## 🎨 Design Philosophy

### Deep Earth Aesthetic
The app employs a sophisticated "Deep Earth" color palette inspired by natural materials and landscapes:

- **Base Tones**: Charcoal (#1A1A1A), Black Pearl (#121212), Stone Grey (#2C2C2C)
- **Natural Accents**: Silk (#F5F5F0), Sand (#E6E2D8), Terracotta (#BC6C55)
- **Organic Highlights**: Moss Green (#4A5D4F), Faded Gold (#C2B280)

### UI/UX Principles
- **Cinematic Parallax**: Multi-layer parallax scrolling in headers
- **Editorial Typography**: Serif headlines paired with sans-serif body text
- **Minimal Brutalism**: Zero-radius buttons, strong geometry, generous whitespace
- **Collapsing Toolbars**: Dramatic header transformations on scroll
- **Material Design 3**: Adaptive components with custom theming

---

## 🏗️ Technical Architecture

### Core Technologies
- **Language**: Java 11
- **Min SDK**: 24 (Android 7.0 Nougat)
- **Target SDK**: 35 (Android 15)
- **Build System**: Gradle 8.11.1 with AGP 8.9.2

### Architecture & Libraries
- **UI Framework**: View Binding for type-safe view access
- **Navigation**: Fragment-based architecture with bottom navigation
- **Image Loading**: Glide 4.16.0 for efficient image caching
- **Database**: SQLite with custom DatabaseHelper abstraction
- **Design**: Material Components 3 with custom theming

### Custom Components
- **EcoButton**: Premium button with magnetic touch feedback
- **CinematicInput**: Glass-morphism input fields with custom animations
- **ParallaxScrollView**: Custom parallax implementation for depth

### Project Structure
```
app/
├── activity/           # All activity classes
│   ├── LoginActivity
│   ├── RegisterActivity
│   ├── MainActivity
│   ├── RoomDetailsActivity
│   ├── ActivityBookingActivity
│   └── GreenInitiativesActivity
├── fragment/           # Fragment components
│   ├── HomeFragment
│   ├── RoomsFragment
│   ├── ActivitiesFragment
│   └── ProfileFragment
├── adapter/            # RecyclerView adapters
│   ├── RoomAdapter
│   ├── ActivityAdapter
│   ├── BookingAdapter
│   └── NatureReserveAdapter
├── model/              # Data models
│   ├── User
│   ├── Room
│   ├── Activity
│   ├── Booking
│   ├── ActivityReservation
│   └── NatureReserve
├── database/           # Data persistence
│   └── DatabaseHelper
├── ui/                 # Custom UI components
│   ├── EcoButton
│   ├── CinematicInput
│   └── ParallaxScrollView
└── util/               # Utilities
    ├── NotificationHelper
    └── PasswordHasher
```

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio**: Ladybug | 2024.2.1 or newer
- **JDK**: Version 11 or higher
- **Android SDK**: API Level 35
- **Gradle**: 8.11.1 (included via wrapper)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/hareeshkar/EcoStay-Retreat-Android.git
   cd EcoStay-Retreat-Android
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory

3. **Sync Gradle**
   - Android Studio will automatically sync Gradle dependencies
   - Wait for the build to complete

4. **Run the app**
   - Connect an Android device or start an emulator
   - Click the "Run" button (▶️) or press `Shift + F10`

### First Launch
The app includes pre-seeded data for testing:
- **Sample Rooms**: 4 unique accommodations with varying prices
- **Activities**: 3 curated experiences (Hike, Workshop, Bird Watching)
- **Nature Reserves**: 5 protected areas with descriptions

Create a new account or explore the booking system immediately!

---

## 📱 App Walkthrough

### 1. Authentication
- **Login Screen**: Cinematic entrance animations with glassmorphic inputs
- **Registration**: Full name, email, password with validation
- **Remember Me**: Persistent sessions across app restarts

### 2. Home Dashboard
- **Personalized Greeting**: "Hello, [Your Name]"
- **Featured Attractions**: Hero carousel of nature reserves
- **Quick Actions**: Navigate to rooms, activities, or green initiatives
- **Collapsing Header**: Dramatic parallax effect on scroll

### 3. Room Booking
- **Editorial Card Layout**: Large imagery with overlay typography
- **Room Details**: Full-screen detail view with pricing
- **Date Selection**: Material date pickers for check-in/check-out
- **Instant Validation**: Real-time availability checking

### 4. Activity Reservations
- **Featured Activity Card**: Hero card with gradient overlay
- **Activity List**: RecyclerView of all available experiences
- **Smart Scheduling**: Time constraints based on activity type
- **Confirmation Flow**: Review → Confirm → Notification

### 5. Profile Management
- **360° Collapsing Header**: Multi-layer parallax with profile photo
- **Editable Fields**: In-line editing for name, phone, address, nationality
- **Booking Overview**: Tabs for room bookings and activity reservations
- **Photo Upload**: Camera integration for profile pictures

---

## 🗄️ Database Schema

### Tables

**users**
- `id` (INTEGER, PK)
- `full_name` (TEXT)
- `email` (TEXT, UNIQUE)
- `password_hash` (TEXT)
- `phone` (TEXT)
- `dob` (TEXT)
- `nationality` (TEXT)
- `address` (TEXT)
- `profile_picture` (TEXT)

**rooms**
- `id` (INTEGER, PK)
- `room_type` (TEXT)
- `description` (TEXT)
- `price_per_night` (REAL)
- `image_url` (TEXT)

**bookings**
- `id` (INTEGER, PK)
- `user_id` (INTEGER, FK)
- `room_id` (INTEGER, FK)
- `check_in_date` (TEXT)
- `check_out_date` (TEXT)

**services** (Activities)
- `id` (INTEGER, PK)
- `service_name` (TEXT)
- `description` (TEXT)
- `image_url` (TEXT)

**service_reservations**
- `id` (INTEGER, PK)
- `user_id` (INTEGER, FK)
- `service_id` (INTEGER, FK)
- `reservation_date` (TEXT)
- `reservation_time` (TEXT)

**nature_reserves**
- `id` (INTEGER, PK)
- `name` (TEXT)
- `description` (TEXT)
- `image_url` (TEXT)

---

## 🎯 Roadmap

### Planned Features
- [ ] **Payment Integration**: Stripe/PayPal for real transactions
- [ ] **Firebase Backend**: Replace SQLite with cloud database
- [ ] **Push Notifications**: FCM for remote notifications
- [ ] **Maps Integration**: Google Maps for location visualization
- [ ] **Reviews & Ratings**: User feedback system
- [ ] **Favorites**: Bookmark rooms and activities
- [ ] **Multi-language Support**: Internationalization (i18n)
- [ ] **Dark Mode Toggle**: User-controlled theme switching
- [ ] **Offline Mode**: Cached data for offline viewing
- [ ] **Social Sharing**: Share experiences on social media

### Enhancements
- [ ] **Unit Tests**: Comprehensive test coverage
- [ ] **UI Tests**: Espresso integration tests
- [ ] **CI/CD Pipeline**: Automated builds and deployments
- [ ] **Analytics**: Firebase Analytics integration
- [ ] **Crash Reporting**: Firebase Crashlytics
- [ ] **Performance Monitoring**: App profiling and optimization

---

## 🤝 Contributing

Contributions are welcome! Please follow these guidelines:

1. **Fork the repository**
2. **Create a feature branch**: `git checkout -b feature/AmazingFeature`
3. **Commit your changes**: `git commit -m 'Add some AmazingFeature'`
4. **Push to the branch**: `git push origin feature/AmazingFeature`
5. **Open a Pull Request**

### Code Style
- Follow [Android Kotlin Style Guide](https://developer.android.com/kotlin/style-guide) principles
- Use meaningful variable/method names
- Add comments for complex logic
- Maintain consistent indentation (4 spaces)

---

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

## 👨‍💻 Developer

**Hareeshkar Ravi**

- GitHub: [@hareeshkar](https://github.com/hareeshkar)
- Email: hareeshkar@example.com

---

## 🙏 Acknowledgments

- **Material Design**: Google's design system
- **Glide**: Bumptech for image loading library
- **Android Community**: For extensive documentation and support
- **Inspiration**: Sustainable tourism and eco-friendly hospitality

---

## 📸 Screenshots

> *Screenshots coming soon!*

---

## 📊 Statistics

- **Lines of Code**: ~5,000+
- **Java Files**: 34
- **XML Layouts**: 20+
- **Custom Views**: 3
- **Database Tables**: 6
- **Activities**: 6
- **Fragments**: 6
- **Adapters**: 5

---

## 🐛 Known Issues

- Profile photo upload works only with device storage permissions
- Date pickers may not respect locale settings on older Android versions
- Notification permissions require manual grant on Android 13+

For bugs and feature requests, please [open an issue](https://github.com/hareeshkar/EcoStay-Retreat-Android/issues).

---

<div align="center">

**Built with ❤️ for sustainable travel**

⭐ Star this repository if you find it helpful!

</div>
