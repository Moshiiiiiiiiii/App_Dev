# Implementation Plan - Fix ImageView Constraints and Positioning

The user is experiencing issues where `ImageView`s in the `AdminDashboardActivity` are not staying in their intended positions. This is caused by missing layout constraints in the `ConstraintLayout` (making them jump to the top-left at runtime) and potentially unintended placement in the `LinearLayout`.

## Proposed Changes

### [Component] UI - Admin Dashboard

#### [MODIFY] [activity_admin_dashboard.xml](file:///C:/Users/salon/Downloads/QuizApp/app/src/main/res/layout/activity_admin_dashboard.xml)
- **Fix `imageView6` (Add Icon)**:
    - Add constraints to align it to the left side of the "Create New Quiz" card.
    - Position it vertically centered.
- **Fix `imageView2` (Decorative Icon)**:
    - Add constraints to position it on the right side, potentially overlapping or near the arrow, based on the editor's absolute position.
- **Fix `imageView7`**:
    - Remove this if it was added by mistake at the bottom of the screen.
    - *Assumption*: Since it uses the same placeholder as `imageView2`, it might be an accidental duplication.

## Verification Plan

### Manual Verification
- Open the layout in the Android Studio Layout Editor.
- Verify that all "unconstrained view" warnings are gone.
- Run the app and verify that the icons in the "Create New Quiz" button stay in their correct spots.
- Check that the bottom of the screen is clean (no extra placeholder image).
