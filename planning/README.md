# Overview

For this project, the CEO wants you to build an online multiplayer board game platform with a few sample games
to showcase the functionality. This project will be in three iterations. Iteration 1 will be the planning stage, where
you must design and plan out the features for your project. Iteration 2, you will review and critique the designs
and plans of another group. Iteration 3, you will receive feedback and design changes from another team in the
company evaluating your work, and you must re-design and implement those changes. You can (and should) begin
building your system before Iteration 2; however, be aware that you will need to make changes based on the
feedback you receive.

# Project Structure

## For Project Iteration 1

**In the root directory:**

- **team.md**
  - Contains the name and corresponding UCID of each group member.

- **README.md**
  - Contains information about every file's location and their purpose.

All planning diagrams, documents, etc can be found within the `planning` folder within the root directory.

**In the planning directory:**

`.data`

Consists of all source files used to make the diagram images, document files, etc.

`planning/diagrams`

Holds all diagrams pertaining to project planning.
The diagrams are numbered in order of the team they are made by.

(in order from left to right: Game Logic, GUI, Networking, Authentication and Profiling, Leaderboard and Matchmaking)

- `planning/diagrams/class_diagrams`
  - 01 - 03: Class diagrams related to the Game Logic team.
  - 04 - 08: Class diagrams that concern the work of the GUI team.
  - 09 - 10: Class diagrams that relate to the Networking team's tasks.
  - 11 - 12: Class diagrams pertaining to the Authentication and Profiling team.
  - 13 - 14: Class diagrams that concern the Leaderboard and Matchmaking team.
- `planning/diagrams/miscellaneous_diagrams`
  - ui_mockup 01 - 05: mid-fi / hi-fi design mockup iterations for how the game-page interface is to be designed/
  - user_flow_diagram: Outlines the general procedure for how a user uses the system and performs basic processes like logging in.
- `planning/diagrams/sequence_diagrams`
  - 01 - 03: Sequence diagrams related to the Game Logic team.
  - 04 - 05: Sequence diagrams that relate to the Networking team's tasks.
  - 06: Sequence diagrams pertaining to the Authentication and Profiling team.
  - 07 - 08: Sequence diagrams that concern the Leaderboard and Matchmaking team.
- `planning/diagrams/use_case_diagrams`
  - 01 - 02: Class diagrams related to the Game Logic team.
  - 03 - 11: Class diagrams that relate to the Networking team's tasks.
  - 12 - 16: Class diagrams pertaining to the Authentication and Profiling team.
  - 17 - 18: Class diagrams that concern the Leaderboard and Matchmaking team.
  - 
`planning/documents`

Holds all documents pertaining to project planning.

project_planning.pdf: Outlines the general plan of our project, and the work of each team.
project_timeline.pdf: Outlines the rough timeline for our project.

- `planning/documents/miscellaneous_documents`
  - game_design_document.md: A document outlining the functions and implementation plans for the following games: Chess, Tic-tac-toe, and Connect 4
- `planning/documents/use_cases`
  - use_case_description_xx.pdf: Documents outlining the general uses cases for their corresponding subject. xx is replaced by their corresponding subject. (e.g.: use_case_description_chess.pdf)