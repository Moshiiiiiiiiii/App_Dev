# Walkthrough - Dashboard Design Unlock

I have updated all your dashboard buttons to use "Bias Constraints," which unlocks the ability for you to drag and drop text and images anywhere you want within the Android Studio Layout Editor.

## Changes Made

### 1. Fully Constrained Every Element
- **Updated** [activity_admin_dashboard.xml](file:///C:/Users/salon/Downloads/QuizApp/app/src/main/res/layout/activity_admin_dashboard.xml):
    - Added `app:layout_constraintEnd_toEndOf="parent"` and `app:layout_constraintBottom_toBottomOf="parent"` to all TextViews and ImageViews inside the buttons.
    - Every element is now connected to all four sides of its card.

### 2. Enabled Bias Positioning
- Replaced all fixed `layout_marginStart` and `layout_marginTop` with `app:layout_constraintHorizontal_bias` and `app:layout_constraintVertical_bias`.
- **How it works**: By having connections to both sides (Left/Right) and Top/Bottom, you can now use the **Bias Sliders** in the Attributes panel or simply **drag the item** in the visual editor. It will stay exactly where you leave it.

## Verification Results

### Layout Editor Check
- You can now select any Title, Subtitle, or Icon and move it freely.
- The Layout Editor will automatically update the `bias` percentage to keep the position consistent across different screen sizes.

### Build Status
> [!NOTE]
> The project builds successfully with these responsive constraints.
