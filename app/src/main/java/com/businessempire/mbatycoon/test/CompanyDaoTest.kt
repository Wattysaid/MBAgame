package com.businessempire.mbatycoon.test

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.businessempire.mbatycoon.core.data.database.GameDatabase
import com.businessempire.mbatycoon.core.data.database.dao.CompanyDao
import com.businessempire.mbatycoon.core.data.database.entities.CompanyEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CompanyDaoTest {
    private lateinit var database: GameDatabase
    private lateinit var companyDao: CompanyDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        database = Room.inMemoryDatabaseBuilder(context, GameDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        companyDao = database.companyDao()
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun testInsertAndRetrieveCompany() = runTest {
        val company = CompanyEntity(
            id = "test_id",
            name = "Test Company",
            // ... other fields
        )
        
        companyDao.insertCompany(company)
        val retrieved = companyDao.getCompany("test_id")
        
        assertEquals(company.name, retrieved?.name)
    }
}