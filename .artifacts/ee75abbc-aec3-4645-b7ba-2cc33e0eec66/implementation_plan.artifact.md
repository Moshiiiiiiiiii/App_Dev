# Implementation Plan - Enable Free Movement in Layout Editor

The user wants to be able to move text and images freely to any position within the layout editor. To achieve this in a `ConstraintLayout`, views must be constrained to both sides (Left/Right and Top/Bottom) so that they can be positioned using "Bias" attributes.

## Proposed Changes

### [Component] UI - Admin Dashboard

#### [MODIFY] [activity_admin_dashboard.xml](file:///C:/Users/salon/Downloads/QuizApp/app/src/main/res/layout/activity_admin_dashboard.xml)
- Update all views inside the `MaterialCardView` containers (Titles, Subtitles, Arrows, and Icons) to be "Fully Constrained":
    - Add missing horizontal constraints (ensure every view has both `app:layout_constraintStart_toStartOf="parent"` and `app:layout_constraintEnd_toEndOf="parent"`).
    - Add missing vertical constraints (ensure every view has both `app:layout_constraintTop_toTopOf="parent"` and `app:layout_constraintBottom_toBottomOf="parent"`).
    - Remove fixed `android:layout_marginStart` or `android:layout_marginTop` where they conflict with bias positioning.
    - Add `app:layout_constraintHorizontal_bias` and `app:layout_constraintVertical_bias` to every view.
- Setting these up correctly will allow the Android Studio Layout Editor to show "Bias Sliders" in the Attributes panel, allowing the user to drag the elements anywhere they want.

## Verification Plan

### Manual Verification
- Open the layout in the Android Studio Layout Editor.
- Select a view (e.g., the title text inside a card).
- Verify that you can now drag the view freely within the card, and Android Studio updates the `horizontal_bias` and `vertical_bias` automatically.
- Ensure the layout remains consistent and responsive on the device.
