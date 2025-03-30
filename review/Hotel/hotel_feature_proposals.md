# Hotel Feature Proposals

## Bug Report

### Overview

We propose a feature that allows the user to report any bugs that they encounter with the board game platform.  This feature is intended to enable the user to take an active role in bettering the board game platform.

There should be a button in the menu related to the user’s board game platform settings, or a help/support menu, which allows the user to report a bug and is titled appropriately.

When a player clicks on the button to report a bug, a menu appears which allows the user to select the type of bug, add comments for the developers, and send the report.

A message that confirms that the report was sent is then relayed to the player, after they press the button to submit the bug report.


**Expected impact on the system**:

The addition of the bug report feature consists of a GUI menu, GUI confirmation message and network stubs. No automated system testing the various types of bugs should be implemented.

The GUI team will create a button to report the bug, a pop-up menu with checkboxes or radio buttons to select the type of bug, and a text box for any comments the player wishes to relay to those investigating the bugs.  The team should also create a pop-up message that the reporting player receives after they sent the message, confirming the report was sent.

The networking team will create stubs for the message to be sent to the team which investigates bugs.

**Detail and Implementation suggestions**:

Message categories in bug reports could include crashes, user interface bugs, security bugs, performance bugs, functional bugs, audio bugs, system compatibility bugs,  
and other (where the user specifies the type).

The message confirming that the report has been sent should likely thank the user for their bug report, and assure them that the bug will be investigated and fixed as soon as possible.

There should likely be a text box in the bug report menu which specifically prompts users to write down the steps that the bug investigator should perform to try and reproduce the bug.




## View Rules in Match

### Overview

We are proposing that the player should be able to view the rules of the game mid-match.
Players will be able to view the rules of the game that they are playing in the match as well as in the main menu.  This feature is intended to improve player experience when playing matches of any board game.

Additionally, a search bar should be implemented, allowing the user to search for keywords. The player will see any highlighted text in the rules for any text that matches with what they have entered in the search bar.  Highlighting the string entered into the search bar will allow the user to more quickly find the rule they are looking for, rather than the user being brought to a block of text which they then need to parse.

**Expected impact on system**:

The proposed feature is a rework of the existing “View Rules” feature which only allows the player to read the rules of each game in the main menu, and has no search function.

The GUI team will need to create a button which will bring up the rules of the game being currently played.  They will also need to create a window in which the rules can be viewed by the player.  A search bar within that window should also be created.

**Detail and implementation suggestions**:

The button to access the rules of the game could be a book icon in the right top corner of the game board (assuming the opponent’s name and profile picture are on the top left corner).

The button to access the rules of the game should be placed near the settings button (if there is one) as to make the rule display button more intuitive to find.

Each variation of the game’s rule-set should likely be accessed separately, rather than listing variations within the main rule-set.

A shortcut keybind for viewing the rules as well as the button would improve player experience.

The rules being displayed on a side panel or collapsible window would allow the user to view the game board when needed, while still having immediate access to the rules.


