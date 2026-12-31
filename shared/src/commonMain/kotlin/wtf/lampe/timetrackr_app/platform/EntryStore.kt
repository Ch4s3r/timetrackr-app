package wtf.lampe.timetrackr_app.platform

interface EntryStore {
    fun load(): String?
    fun save(content: String)
}

expect fun provideEntryStore(): EntryStore
