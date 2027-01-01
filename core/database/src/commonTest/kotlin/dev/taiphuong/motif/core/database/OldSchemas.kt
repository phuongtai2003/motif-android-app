package dev.taiphuong.motif.core.database

private val tablesOfVersionOne = listOf(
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
)

internal val versionOneSchema = tablesOfVersionOne +
    versionSchema(version = 1, identityHash = "84aeb22cdf04d316979ab5951d7b987c")

private val tablesOfVersionTwo = tablesOfVersionOne + listOf(
    "CREATE TABLE IF NOT EXISTS `tag_weights` (`kind` TEXT NOT NULL, `tag` TEXT NOT NULL, `pickedAt` " +
        "INTEGER, `learned` REAL NOT NULL, PRIMARY KEY(`kind`, `tag`))",
    "CREATE TABLE IF NOT EXISTS `design_lessons` (`designId` INTEGER NOT NULL, `amount` REAL NOT NULL, " +
        "PRIMARY KEY(`designId`), FOREIGN KEY(`designId`) REFERENCES `designs`(`id`) ON UPDATE NO ACTION " +
        "ON DELETE CASCADE )",
)

internal val versionTwoSchema = tablesOfVersionTwo +
    versionSchema(version = 2, identityHash = "ccadea2d527a6d7ad23b5cfdd600b8ce")

private val tablesOfVersionThree = tablesOfVersionTwo + "ALTER TABLE `designs` ADD COLUMN `blocksJson` TEXT"

internal val versionThreeSchema = tablesOfVersionThree +
    versionSchema(version = 3, identityHash = "2667abd1156c2b12331ef78708fd7094")

internal val versionFourSchema = tablesOfVersionThree +
    "ALTER TABLE `tag_weights` ADD COLUMN `answered` REAL NOT NULL DEFAULT 0" +
    versionSchema(version = 4, identityHash = "02c38ee151922f64d6cf75892499b67a")

private fun versionSchema(version: Int, identityHash: String) = listOf(
    "CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)",
    "INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '$identityHash')",
    "PRAGMA user_version = $version",
)
