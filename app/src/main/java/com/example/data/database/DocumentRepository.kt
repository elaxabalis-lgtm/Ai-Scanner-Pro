package com.example.data.database

import kotlinx.coroutines.flow.Flow

class DocumentRepository(private val dao: DocumentDao) {
    val allActiveDocuments: Flow<List<DocumentEntity>> = dao.getAllActiveDocuments()
    val favoriteDocuments: Flow<List<DocumentEntity>> = dao.getFavoriteDocuments()
    val trashDocuments: Flow<List<DocumentEntity>> = dao.getTrashDocuments()
    val allFolders: Flow<List<FolderEntity>> = dao.getAllFolders()

    fun getDocumentsInFolder(folderId: String): Flow<List<DocumentEntity>> =
        dao.getDocumentsInFolder(folderId)

    suspend fun insertDocument(document: DocumentEntity) =
        dao.insertDocument(document)

    suspend fun updateDocument(document: DocumentEntity) =
        dao.updateDocument(document)

    suspend fun deleteDocument(document: DocumentEntity) =
        dao.deleteDocument(document)

    suspend fun insertFolder(folder: FolderEntity) =
        dao.insertFolder(folder)

    suspend fun deleteFolder(folderId: String) =
        dao.deleteFolderById(folderId)
}
