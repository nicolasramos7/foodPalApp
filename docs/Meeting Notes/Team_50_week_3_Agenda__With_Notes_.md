# Team 50's week 3 Agenda

| Key | Value |
| --- | --- |
| Date : | 28.11.2025 |
| Time : | 14:45 |
| Location : | Drebellweg PC Hall 2 |
| Chair | Zeynep |
| Minute Taker | Nico |
| Attendees : | Momchil, Nico, Xinyi, Aryan |

## Total estimated time (42 min)
## Agenda Items:
### Before we get started:
- Opening by chair (1 min )
- Check-in : How is everyone doing ? (1 min )
    - Everyone is doing good. 100 lines have been met by everyone except Zeynep (dependency delays...), but we all agree that we are on a good path.
- Approval of the agenda - Does anyone have any additions ? (1 min )
    - Yes, everyone has approved.
- Approval of last minutes - Did everyone read the last minutes ? Do you approve of these ? (1 min )
    - Yes, the timing was agreed upon.
### Questions for TA:
- Clarification of milestones and issues (3 min)
  - Clarified by TA: An important part of the planning grade is setting milestones. A milestone consists of issues which we should ideally set before hand to complete that week. If not all issues in a milestone are met, they are added to next week's milestone.
- Additional Question: is there a specific platform to set milestones?
  - Clarified by TA: ideally all should be done on gitlab so the TA can see milestones are being set and issues are being defined, assigned and met.
- Additional Question: Do imports count as lines of code?
  - Clarified by TA: Yes
- Additional Comment by TA: Issues in general are tasks. The user story should be broken down into issues and then that issue could/should be broken down into smaller tasks.

### Announcements by the TA (4 min)
- Announcement 1: Today they will check the personal process (make sure it has been completed). The personal process check will consist of:
  - Create a finished demo
  - 100 lines of code
  - A meaningful contribution
- Announcement 2: If your personal process is not met, you will receive an email early next week
- Announcement 3: Week 5 (midterm week) GitLab will not be fully operational (from wednesday of that week to next wednesday)
  - You can still do local commits on computer
  - Ensure everything is up to date before wednesday

### Presentation of the current app to TA (4 min )
- The current demo was presented and the entity structure was explained.
### Today's topics:
#### Talking Points : ( Inform / brainstorm / decision making / discuss )
- Brief summary of what we did on Sunday's online meeting and Tuesday (5 min)
    - On Sunday, we agreed that work distribution would be easier to set up on our face-to-face meeting on Tuesday (especially as its the first week of coding)
    - On Sunday we decided to use the IP exam checkstyle, but saw that the template project raised many warnings and errors, so we changed a few things in the checkstyle (mainly that no Javadoc should be a warning and not an error)
    - Tuesday we established work distribution, dependencies and fully implemented the checkstyle.
    - Question for the group: Seeing how last Sunday's meeting didn't help a lot, should we have one this Sunday?
      - Agreed upon answer: Yes, we now have things to discuss on Sunday and it should be easier to establish work distributions having started coding
    - Note: creating a clear and formalized work distribution list and document was a good idea, we should try to do that each week
    - Note 2: dependencies was difficult and stressful, but now there will hopefully be less dependencies.
- Round: what has everyone completed (code/review), any issues/struggles? (8 min)
    - DEV A: Created recipe, ingredient and recipeIngredient entities and their respective classes. Repos were also created, but since there is no complex query yet, the repo is just two lines. Issue faced was deciding whether attribute fields should be public/private
    - DEV B: made DTO Objects and their respective Services and Controllers, enabling a working storage of Java objects in JSON form. Issue, to test, a initialization class was created to place sample data in the DB.
    - DEV C: Implemented config system for JSON, added a navigation functionality allowing the user to switch screens. Additionally wired JavaFX and Guice setup. Note that for the screens, an ENUM for list and details had to be made
    - DEV D: made two methods (getRecipes and getIngredients) which converts JSON back to DTO objects and created a server API class
    - DEV E: Loaded API and used SceneBuilder to create menus. Coded a left button controller that when clicked, it shows a new table. No usage for now but more of a template.
    - DEV F: Started but hasn't finished (because of dependencies). If 100 lines of code aren't met by Friday midnight, tests will be written.
  
    - Question for TA: What is the min review lines/length/detail?
      - Response: Minimum of 100 characters, more info on Brightspace.


- Clarify next week's work and start discussing distribution (6 min)
  - People have to state their preference of what to implement (from bullet points of project) _by Sunday_
  - Question for TA: If we plan more issues than we actually resolve that week, what do we do?
    - Response: they are added to next week's milestone



### Conclusion:
- Summarize action points : Who, what, when ? (4 min)
  - Didnt clearly decide who does what next week, but we have agreed that should all select a prefered task by Sunday and put it in shared doc.
  - Another note: if someone decides to start working on something, let group chat know.
- Feedback round : What went well and what can be improved next time ? (2 min)
  - Things to improve on for next week: prevent dependencies and establish work distribution early to have time to code
  - Overall feedback: good communication, good individual work, good job of listing and distributing all tasks and dependencies.
  - Additional feedback: none
- Planned meeting duration != actual duration ? Where / why did you misestimate ? (1 min)
    - Good timing.
- Question round : Does anyone have anything to add before the meeting closes ? (2 min)
    - Help to set up checkstyle.
    - Help to fix client? _Resolved_
- Closure (1 min) 