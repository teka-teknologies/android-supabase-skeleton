# Project Skeleton

This branch serves as a comprehensive starting point for new projects based on the StoreMngr architecture.

## Architecture Highlights
- **Navigation**: Structured using Jetpack Compose Navigation with nested graphs (`AuthNavGraph`, `MainNavGraph`).
- **Authentication**: Managed centrally by `AuthManager`, supporting online/offline states and Supabase Auth.
- **Dependency Injection**: Hilt is used for DI, including `SupabaseClient` and `NetworkMonitor`.
- **MVVM Pattern**: Feature-based package structure with clear separation between UI (Screen), State (UiState), and Logic (ViewModel).
- **Styling**: Material 3 based theme with custom brand colors and reusable UI components.

## How to use this Skeleton
1. **Clone/Checkout**: Checkout the `project-skeleton` branch.
2. **Rename Packages**: Update the package name from `com.teka.storemngr` to your project's package name.
3. **Configure Supabase**: Update `BuildConfig.SUPABASE_URL` and `BuildConfig.SUPABASE_KEY` in your `local.properties` or `gradle.properties`.
4. **Create New Features**: Use the `presentation.feature_template` as a guide to create new features.
5. **Update Navigation**: Add your new screens to `AppScreens.kt` and `MainNavGraph.kt`.

## Reusable Components
Check `com.teka.storemngr.utils.ui_components` for:
- `StoreMngrTopAppBar`
- `CustomInputTextField2`
- `CustomSnackbarHost`
- `HandleSnackbarMessages`
