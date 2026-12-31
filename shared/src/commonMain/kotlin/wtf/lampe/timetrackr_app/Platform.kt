package wtf.lampe.timetrackr_app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform