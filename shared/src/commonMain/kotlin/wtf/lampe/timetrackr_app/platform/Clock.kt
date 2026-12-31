package wtf.lampe.timetrackr_app.platform

import wtf.lampe.timetrackr_app.model.EntryTime

expect fun nowTime(): EntryTime

expect fun nowMillis(): Long
