## Team 50 – Week 6 Meeting Minutes

| Key              | Value                        |
| ---------------- | ---------------------------- |
| **Date**         | 18.12.2025                   |
| **Time**         | 14:45                        |
| **Location**     | Online                       |
| **Chair**        | Kerim                        |
| **Minute Taker** | Aryan                        |
| **Attendees**    | Zeynep, Nico, Xinyi, Momchil |

---

## Total Estimated Time: 43 minutes

**Actual Time:** ~40 minutes

---

## Agenda Items

### 1. Before We Get Started (7 min)

* **Opening by Chair** (0 min)
* **Check-in Round** (5 min total)

  * How is everyone doing?
  * How were the exams?
  * What issue did you aim to resolve this week?
  * Was the issue resolved?
  * Any additional remarks?

**Individual Updates:**

* **Kerim:** Started working on Section 4.4, adding multi-token search bar functionality (search by recipe name and ingredients).

* **Aryan:** Worked on CRUD for preparation steps. Added functionality to download a recipe where the user is promped on where they want to save the txt file.

* **Nico:** Added a UI button to download a recipe as a text file. Implemented a `favorite` boolean attribute linked to a UI button (favorite / unfavorite functionality).

* **Zeynep:** Worked on fixing the bug where cloned recipes could not be deleted. Also is going to handle the case where a favorite recipe is deleted by someone else, a warning is shown.

* **Xinyi:** Worked on renaming and updating ingredients. Changes still need to be merged.
* **Momchil:** Will work on add and delete ingredients. 

* **Approval of Agenda** (1 min)

  * No additions. Agenda approved by everyone.

---

### 2. What We Did This Week (3 min)

* On Sunday, the team met to review what had already been completed and what was still missing from the basic requirements.
* Tasks and issues were reassigned
* Some team members began working on extra features.
* It was agreed that a Tuesday meeting was not necessary, as everyone was clear on their tasks.
* **Weekly Milestone Defined:** *Finish all basic requirements*.

---

### 3. Questions for the TA (15 min)

**Q1:** What is the difference between the search function in the basic requirements and the one described in Section 4.4?

* **Answer:**

  * The **basic requirement** is browsing: viewing all recipes in a list format.
  * Section **4.4** refers to an **extra search feature**, e.g. searching recipes by name or ingredients.

**Q2:** Can the reviewer handle merge conflicts themselves while reviewing a Merge Request?

* **Answer:**

  * Ideally, conflicts should be resolved by the person who created them.
  * Reviewers are contributors too, but generally should avoid resolving conflicts themselves.

**Q3:** When Kerim resolved a conflict in Aryan’s MR, does that count against the weekly review requirement?

* **Answer:**

  * It should be okay and does not negatively impact the review requirement.

**Q4:** Is it acceptable to create a Merge Request that only contains tests?

* **Answer:**

  * Tests and code should ideally be added together.
  * Contributions should be gradual, with tests added alongside features.

**Q5:** If a feature is merged without tests, what should be done regarding tests?

* **Answer:**

  * Tests should be added whenever possible.
  * TAs may run scripts to check weekly test contributions.
  * Best practice: include tests and features in the same MR.

---

### 4. Announcements by the TA (5 min)

* Everyone should carefully review the **rubric on Brightspace**.
* There are **two more formative rubrics** coming up.
* **Buddy Check** has been graded:

  * Feedback must be skill-based (TOPS model), not personality-based.
  * Comments like “nice person” or “pleasant to work with” are **not allowed**.
  * Tips must be given to everyone, even strong coders.
  * This is important because the **summative buddy check is pass/fail**.

---

### 5. Presentation of the App to the TA (2 min)

* A short formative demo was given to show current progress and implemented features.

---

### 6. Today’s Topics

#### 6.1 Address Work Distribution and Testing (5 min)

* By the end of the project, all members should have a balanced contribution in **UI and database/backend code**.
* Testing was emphasized again:

  * Who has written tests?
  * Who still needs to contribute tests?
* **Status:** Everyone has contributed at least **100 lines** of backend and frontend code.

---

#### 6.2 Address Merge Request (MR) Discussions (6 min)

* Discussion on when to:

  * Open a discussion under an MR
  * Simply leave review comments
* Agreement:

  * Use **priority labels** to guide the review process.
  * Higher priority MRs should have **more reviewers** and discussion.
* Emphasis on clear communication, both in MRs and via group chat.

---

#### 6.3 Goal Review: Basic Requirements (6 min)

* **Goal:** Finish all basic requirements by the Christmas break.
* **Status:** Goal achieved.
* **Next Steps (Next 3 Weeks):**

  * Focus on extra requirements.
  * For members with resits: assign simpler tasks.
  * For others: distribute remaining work evenly.
  * Preferably work on the **same extra features** to keep the project organized and well-polished.

---

#### 6.4 Week 7 and Exam Resits (5 min)

* Identify who has resit exams in Week 7.
* Adjust workload accordingly to ensure fairness and progress.

---

#### 6.5 Preparation for Next Meeting & Holidays (5 min)

* Some members will continue working during the holidays.
* Agreed to hold a **Sunday meeting before Week 7** to discuss milestones and planning.
* Communication will continue via whatsapp.
* **Suggested Extra Feature:** Nutritional value requirement.

---

### 7. Conclusion (5 min)

* **Summary:**

  * The team stayed on track and successfully finished the basic requirements.
  * Work distribution has been fair and consistent.
  * Extra features will be discussed and developed over the holidays.

* **Feedback Round:**

  * **What went well:** Good work distribution, meeting the main milestone.
  * **What to improve:** More detailed MR review discussions.

* **Timing Reflection:**

  * Planned: 43 minutes
  * Actual: ~40 minutes
  * Timing was well estimated.

* **Final Questions:** None.

