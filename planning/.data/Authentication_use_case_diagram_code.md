User Login

@startuml
actor "Player" as Player
title: User Login
usecase "User Login" as UL
usecase "Enter username and password" as EUP
usecase "Validate credentials" as VC
usecase "Account temporarily locked after multiple failed sign in attempts" as ATL
usecase "Notify on invalid credentials" as NIC
usecase "Recover password" as RP

Player -- UL
UL ..> EUP : <<include>>
EUP ..> VC : <<include>>
EUP ..> NIC : <<include>>
EUP ..> ATL : <<extend>>
ATL ..> RP : <<extend>>

@enduml


Update Profile Game Statistics

@startuml
actor "Player" as Player
title: Update Profile Game Statistics

usecase "Update Profile Game Statistics" as UPGS
usecase "Player finishes game" as PFG
usecase "Update statistics" as UC
usecase "Notify player if system fails" as NP
usecase "Attempt data recovery in case of corruption" as ADR
usecase "Recalculate win rate" as RWR
usecase "Update best win streak" as UBWS
usecase "Update average moves" as UAM
usecase "Player can view updated statistics" as PUS

Player -- UPGS
UPGS ..> PFG : <<include>>
UPGS ..> UC : <<include>>
UC ..> NP : <<include>>
UC ..> ADR : <<include>>
UC ..> RWR : <<extend>>
UC ..> UBWS : <<extend>>
UC ..> UAM : <<extend>>
UC --> PUS 
@enduml


Handle Connection Loss and Reconnection

@startuml
actor "Player" as Player
actor "Server" as Server
title: Handle Connection Loss and Reconnection

usecase "Handle Connection Loss and Reconnection" as HCRR
usecase "Detect Loss of Connection" as DLC
usecase "Notify Player of Connection Issue" as NPCI
usecase "Attempt Reconnection" as AR
usecase "Resynchronize Game Data" as RGD
usecase "Return to Main Menu" as RMM

Player -- HCRR
HCRR ..> DLC : <<include>>
HCRR ..> NPCI : <<include>>
HCRR ..> AR : <<include>>
AR ..> RGD : <<extend>>
AR ..> RMM : <<extend>>
Server -- AR
@enduml
