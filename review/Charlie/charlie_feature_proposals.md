# Charlie Feature Proposals

## Achievement & Badge system

### Overview

We propose an achievement system tied to the player’s profile, so as to get players’ invested in their accounts.  Achievements will mark major achievements that the player has attained, such as high leaderboard placements, skillful in-game feats and milestones for player wins.

There should be a viewable section with a list of all achievements, both locked and unlocked, in the player’s profile menu.  The menu will display the achievement name,  description for the method to unlock it, unlock status, and date unlocked (if applicable).  Players will be able to view the date it was earned in the achievement section of the profile menu and will be notified when an achievement is unlocked.


**Expected impacts on the system**:

The implementation of the achievement system mainly requires the addition of features implemented by the authentication and profile team and GUI team.  No significant reworks of existing systems is required to implement the achievement system.

Authentication and profile team will need to create achievements, and a system to store them within the user profile.  They will likely need to create a counter to store the number of games won for each game, and increment it whenever the player wins.  The team may also need a counter to keep track of the player’s win streak.

GUI team will need to create an achievement menu that is accessible from the user’s profile.  They will need to design the achievement menu presentation in a way that makes it clear which achievements are locked and which are unlocked.  They will also need to implement the notification visuals for when an achievement is unlocked.


**Design and implementation suggestions**

Achievements should represent the completion of considerable milestones and impressive feats during their board game career.  Milestone examples include winning x (1, 5, 10, 50, 100, 1000) number of matches for each specific game, and or having a win streak of x (1, 3, 5, 10).  Impressive feat achievements could include getting an early win in x number of turns (changes based on the expected length of each game), and getting a win in checkers without any of the player’s pieces being turned into kings.  High leaderboard placements can also be unlock conditions for achievements.

Locked achievements should be visually distinguishable from unlocked achievements. This could be done by a padlock symbol indicating that it is locked, or by having unlocked achievements be greyed out, while unlocked ones appear in colour.

Some achievements may be locked behind hidden conditions, wherein the unlock condition text does not exist, but the majority of unlock conditions should be visible text for the player to read in the achievement menu.

Players should be notified when an achievement is unlocked.  This could be done by a pop-up notification, or an icon in the achievement tab of the player’s profile.


## Ability to Report Offensive Messages

### Overview

We propose the feature for a user to report messages should the in-game chat between players be abused.  This feature is intended to moderate the in-game chat and encourage players to act in a courteous manner.

When a player clicks on a message their opponent has sent in the in-game chat, the option should be given to report the message.  When report message is selected, a menu allowing the user to select the type of inappropriate message, along with any comments to send with the report.

Upon sending the report, a message to confirm that the report was sent is relayed to the player.

**Expected impacts on the system**:

It is not reasonable to implement an automated system to assess reports and enact temporary or permanent bans on accounts. Thus, the addition of the feature consists of a GUI menu, GUI message and network stubs.

The GUI team will create a button to report a message, a pup-up menu with checkboxes or radio buttons to select the type of inappropriate message, and a text box for any comments the player wishes to relay to moderation.  The team should also create a pop-up message confirming the report was sent, which the reporting player receives after they sent the message.

The networking team will create stubs for the message to be sent to the moderation team/system.

**Design and implementation suggestions**:

Message categories in message reports could include harassment/threat messages, spam/scam messages, hate speech, graphic content and other (where the user specifies the type).

The message confirming that the report has been sent should likely thank the user for their report, and assured the message will be reviewed and the appropriate action will be taken against the message sender.
