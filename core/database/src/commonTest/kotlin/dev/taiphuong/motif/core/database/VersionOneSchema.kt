package dev.taiphuong.motif.core.database

internal val versionOneSchema = listOf(
    "CREATE TABLE IF NOT EXISTS `designs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
        "`templateId` TEXT NOT NULL, `componentType` TEXT NOT NULL, `title` TEXT NOT NULL, `tokensJson` " +
        "TEXT NOT NULL, `slotsJson` TEXT NOT NULL, `tagsJson` TEXT NOT NULL, `source` TEXT NOT NULL, " +
        "`parentId` INTEGER, `userPrompt` TEXT, `feedId` INTEGER, `position` INTEGER, `createdAt` INTEGER " +
        "NOT NULL, `seenAt` INTEGER, `bookmarkedAt` INTEGER, `hiddenAt` INTEGER, `thumbnailPath` TEXT)",
    "CREATE INDEX IF NOT EXISTS `index_designs_feedId_position` ON `designs` (`feedId`, `position`)",
    "CREATE INDEX IF NOT EXISTS `index_designs_bookmarkedAt` ON `designs` (`bookmarkedAt`)",
    "CREATE INDEX IF NOT EXISTS `index_designs_parentId` ON `designs` (`parentId`)",
    "CREATE TABLE IF NOT EXISTS `collections` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` " +
        "TEXT NOT NULL COLLATE NOCASE, `createdAt` INTEGER NOT NULL)",
    "CREATE UNIQUE INDEX IF NOT EXISTS `index_collections_name` ON `collections` (`name`)",
    "CREATE TABLE IF NOT EXISTS `collection_designs` (`collectionId` INTEGER NOT NULL, `designId` " +
        "INTEGER NOT NULL, `addedAt` INTEGER NOT NULL, PRIMARY KEY(`collectionId`, `designId`), FOREIGN " +
        "KEY(`collectionId`) REFERENCES `collections`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , " +
        "FOREIGN KEY(`designId`) REFERENCES `designs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
    "CREATE INDEX IF NOT EXISTS `index_collection_designs_designId` ON `collection_designs` " +
        "(`designId`)",
    "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
    "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, " +
        "'84aeb22cdf04d316979ab5951d7b987c')",
    "PRAGMA user_version = 1",
)
