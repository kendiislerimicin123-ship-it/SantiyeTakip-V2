package com.santiye.takip.data.local

import android.content.Context
import androidx.room.Room
import com.santiye.takip.data.local.dao.AdvanceDao
import com.santiye.takip.data.local.dao.AttendanceDao
import com.santiye.takip.data.local.dao.MaterialDao
import com.santiye.takip.data.local.dao.SiteDao
import com.santiye.takip.data.local.dao.WaybillDao
import com.santiye.takip.data.local.dao.WorkerDao
import com.santiye.takip.data.repository.BackupRepository
import com.santiye.takip.data.repository.MaterialRepository
import com.santiye.takip.data.repository.SiteRepository
import com.santiye.takip.data.repository.StockNotificationService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.santiye.takip.data.local.dao.ExpenseDao
import com.santiye.takip.data.repository.ExpenseRepository
import com.santiye.takip.data.local.dao.SitePhotoDao
import com.santiye.takip.data.repository.SitePhotoRepository

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        )
            .addMigrations(
                AppDatabase.MIGRATION_1_2,
                AppDatabase.MIGRATION_2_3,
                AppDatabase.MIGRATION_3_4,
                AppDatabase.MIGRATION_4_5,
                AppDatabase.MIGRATION_5_6,
                AppDatabase.MIGRATION_6_7,
                AppDatabase.MIGRATION_7_8
            )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun provideExpenseDao(db: AppDatabase) = db.expenseDao()

    @Provides
    @Singleton
    fun provideExpenseRepository(expenseDao: ExpenseDao): ExpenseRepository {
        return ExpenseRepository(expenseDao)
    }

    @Provides
    @Singleton
    fun provideStockNotificationService(
        @ApplicationContext context: Context,
        materialRepository: MaterialRepository,
        siteRepository: SiteRepository
    ): StockNotificationService {
        return StockNotificationService(context, materialRepository, siteRepository)
    }

    @Provides
    @Singleton
    fun provideBackupRepository(
        @ApplicationContext context: Context,
        siteDao: SiteDao,
        workerDao: WorkerDao,
        attendanceDao: AttendanceDao,
        advanceDao: AdvanceDao,
        materialDao: MaterialDao,
        waybillDao: WaybillDao
    ): BackupRepository {
        return BackupRepository(
            context, siteDao, workerDao,
            attendanceDao, advanceDao, materialDao, waybillDao
        )
    }

    @Provides
    @Singleton
    fun provideSiteDao(db: AppDatabase) = db.siteDao()

    @Provides
    @Singleton
    fun provideWorkerDao(db: AppDatabase) = db.workerDao()

    @Provides
    @Singleton
    fun provideAttendanceDao(db: AppDatabase) = db.attendanceDao()

    @Provides
    @Singleton
    fun provideAdvanceDao(db: AppDatabase) = db.advanceDao()

    @Provides
    @Singleton
    fun provideMaterialDao(db: AppDatabase) = db.materialDao()

    @Provides
    @Singleton
    fun provideWaybillDao(db: AppDatabase) = db.waybillDao()

    @Provides
    @Singleton
    fun provideSitePhotoDao(db: AppDatabase) = db.sitePhotoDao()

    @Provides
    @Singleton
    fun provideSitePhotoRepository(dao: SitePhotoDao): SitePhotoRepository {
        return SitePhotoRepository(dao)
    }
}