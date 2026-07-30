# Review Quiz Results Feature

Students will now be able to review their quiz results to see which questions they got right or wrong, including the correct answers.

## Proposed Changes

### Data Model & Database

#### [MODIFY] [QuizResult.kt](file:///C:/Users/Administrator/Downloads/QuizApp/app/src/main/java/com/example/quizapp/data/QuizResult.kt)
-   Add `userAnswersJson: String` to store the student's choices for each question.

#### [MODIFY] [AppDatabase.kt](file:///C:/Users/Administrator/Downloads/QuizApp/app/src/main/java/com/example/quizapp/data/AppDatabase.kt)
-   Increment database version to `4`.

### Quiz Taking Logic

#### [MODIFY] [TakeQuizActivity.kt](file:///C:/Users/Administrator/Downloads/QuizApp/app/src/main/java/com/example/quizapp/ui/TakeQuizActivity.kt)
-   Serialize the `userAnswers` map into a comma-separated string (or simple JSON format) and save it in the `QuizResult` when submitting.

### Result Review UI

#### [NEW] [activity_review_quiz.xml](file:///C:/Users/Administrator/Downloads/QuizApp/app/src/main/res/layout/activity_review_quiz.xml)
-   A new screen featuring a `RecyclerView` to display questions along with the student's choice and the correct answer.

#### [NEW] [item_review_row.xml](file:///C:/Users/Administrator/Downloads/QuizApp/app/src/main/res/layout/item_review_row.xml)
-   Layout for each question in the review list.
-   Visual coding:
    -   **Green background** if the student was correct.
    -   **Red background** if the student was wrong, highlighting both their choice and the correct one.

#### [NEW] [ReviewQuizActivity.kt](file:///C:/Users/Administrator/Downloads/QuizApp/app/src/main/java/com/example/quizapp/ui/ReviewQuizActivity.kt)
-   Activity that fetches the quiz questions and matches them with the stored user answers from the `QuizResult`.

#### [NEW] [ReviewAdapter.kt](file:///C:/Users/Administrator/Downloads/QuizApp/app/src/main/java/com/example/quizapp/adapter/ReviewAdapter.kt)
-   Specialized adapter for the review screen.

### Navigation

#### [MODIFY] [MyResultsActivity.kt](file:///C:/Users/Administrator/Downloads/QuizApp/app/src/main/java/com/example/quizapp/ui/MyResultsActivity.kt)
-   Update the list to be clickable. Clicking a result will open the `ReviewQuizActivity` for that specific attempt.

## Verification Plan

### Manual Verification
-   **Complete a Quiz**: Take a quiz and intentionally get some questions wrong.
-   **Open Review**: Go to "My Results", tap the new result.
-   **Check Accuracy**: Verify that the review screen correctly highlights your wrong answers in red and shows the correct answer in green.
-   **Consistency**: Ensure the score displayed in the list matches the number of correct items in the review.
