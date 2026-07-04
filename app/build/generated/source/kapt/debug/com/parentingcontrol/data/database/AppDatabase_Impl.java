package com.parentingcontrol.data.database;

import androidx.annotation.NonNull;
import androidx.room.DatabaseConfiguration;
import androidx.room.InvalidationTracker;
import androidx.room.RoomDatabase;
import androidx.room.RoomOpenHelper;
import androidx.room.migration.AutoMigrationSpec;
import androidx.room.migration.Migration;
import androidx.room.util.DBUtil;
import androidx.room.util.TableInfo;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.sqlite.db.SupportSQLiteOpenHelper;
import com.parentingcontrol.data.dao.AppLockConfigDao;
import com.parentingcontrol.data.dao.AppLockConfigDao_Impl;
import com.parentingcontrol.data.dao.ParentSettingDao;
import com.parentingcontrol.data.dao.ParentSettingDao_Impl;
import java.lang.Class;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@SuppressWarnings({"unchecked", "deprecation"})
public final class AppDatabase_Impl extends AppDatabase {
  private volatile ParentSettingDao _parentSettingDao;

  private volatile AppLockConfigDao _appLockConfigDao;

  @Override
  @NonNull
  protected SupportSQLiteOpenHelper createOpenHelper(@NonNull final DatabaseConfiguration config) {
    final SupportSQLiteOpenHelper.Callback _openCallback = new RoomOpenHelper(config, new RoomOpenHelper.Delegate(1) {
      @Override
      public void createAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS `parent_settings` (`key` TEXT NOT NULL, `value` TEXT NOT NULL, PRIMARY KEY(`key`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS `app_lock_configs` (`packageName` TEXT NOT NULL, `appName` TEXT NOT NULL, `isLocked` INTEGER NOT NULL, `dailyLimitMinutes` INTEGER NOT NULL, `lockedTimeSlots` TEXT NOT NULL, `temporaryBypassUntil` INTEGER NOT NULL, PRIMARY KEY(`packageName`))");
        db.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)");
        db.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, 'f342d47cefccb2cb345ad94d95720278')");
      }

      @Override
      public void dropAllTables(@NonNull final SupportSQLiteDatabase db) {
        db.execSQL("DROP TABLE IF EXISTS `parent_settings`");
        db.execSQL("DROP TABLE IF EXISTS `app_lock_configs`");
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onDestructiveMigration(db);
          }
        }
      }

      @Override
      public void onCreate(@NonNull final SupportSQLiteDatabase db) {
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onCreate(db);
          }
        }
      }

      @Override
      public void onOpen(@NonNull final SupportSQLiteDatabase db) {
        mDatabase = db;
        internalInitInvalidationTracker(db);
        final List<? extends RoomDatabase.Callback> _callbacks = mCallbacks;
        if (_callbacks != null) {
          for (RoomDatabase.Callback _callback : _callbacks) {
            _callback.onOpen(db);
          }
        }
      }

      @Override
      public void onPreMigrate(@NonNull final SupportSQLiteDatabase db) {
        DBUtil.dropFtsSyncTriggers(db);
      }

      @Override
      public void onPostMigrate(@NonNull final SupportSQLiteDatabase db) {
      }

      @Override
      @NonNull
      public RoomOpenHelper.ValidationResult onValidateSchema(
          @NonNull final SupportSQLiteDatabase db) {
        final HashMap<String, TableInfo.Column> _columnsParentSettings = new HashMap<String, TableInfo.Column>(2);
        _columnsParentSettings.put("key", new TableInfo.Column("key", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsParentSettings.put("value", new TableInfo.Column("value", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysParentSettings = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesParentSettings = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoParentSettings = new TableInfo("parent_settings", _columnsParentSettings, _foreignKeysParentSettings, _indicesParentSettings);
        final TableInfo _existingParentSettings = TableInfo.read(db, "parent_settings");
        if (!_infoParentSettings.equals(_existingParentSettings)) {
          return new RoomOpenHelper.ValidationResult(false, "parent_settings(com.parentingcontrol.data.model.ParentSetting).\n"
                  + " Expected:\n" + _infoParentSettings + "\n"
                  + " Found:\n" + _existingParentSettings);
        }
        final HashMap<String, TableInfo.Column> _columnsAppLockConfigs = new HashMap<String, TableInfo.Column>(6);
        _columnsAppLockConfigs.put("packageName", new TableInfo.Column("packageName", "TEXT", true, 1, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppLockConfigs.put("appName", new TableInfo.Column("appName", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppLockConfigs.put("isLocked", new TableInfo.Column("isLocked", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppLockConfigs.put("dailyLimitMinutes", new TableInfo.Column("dailyLimitMinutes", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppLockConfigs.put("lockedTimeSlots", new TableInfo.Column("lockedTimeSlots", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        _columnsAppLockConfigs.put("temporaryBypassUntil", new TableInfo.Column("temporaryBypassUntil", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY));
        final HashSet<TableInfo.ForeignKey> _foreignKeysAppLockConfigs = new HashSet<TableInfo.ForeignKey>(0);
        final HashSet<TableInfo.Index> _indicesAppLockConfigs = new HashSet<TableInfo.Index>(0);
        final TableInfo _infoAppLockConfigs = new TableInfo("app_lock_configs", _columnsAppLockConfigs, _foreignKeysAppLockConfigs, _indicesAppLockConfigs);
        final TableInfo _existingAppLockConfigs = TableInfo.read(db, "app_lock_configs");
        if (!_infoAppLockConfigs.equals(_existingAppLockConfigs)) {
          return new RoomOpenHelper.ValidationResult(false, "app_lock_configs(com.parentingcontrol.data.model.AppLockConfig).\n"
                  + " Expected:\n" + _infoAppLockConfigs + "\n"
                  + " Found:\n" + _existingAppLockConfigs);
        }
        return new RoomOpenHelper.ValidationResult(true, null);
      }
    }, "f342d47cefccb2cb345ad94d95720278", "3a244b93db463261eef4685a16c41190");
    final SupportSQLiteOpenHelper.Configuration _sqliteConfig = SupportSQLiteOpenHelper.Configuration.builder(config.context).name(config.name).callback(_openCallback).build();
    final SupportSQLiteOpenHelper _helper = config.sqliteOpenHelperFactory.create(_sqliteConfig);
    return _helper;
  }

  @Override
  @NonNull
  protected InvalidationTracker createInvalidationTracker() {
    final HashMap<String, String> _shadowTablesMap = new HashMap<String, String>(0);
    final HashMap<String, Set<String>> _viewTables = new HashMap<String, Set<String>>(0);
    return new InvalidationTracker(this, _shadowTablesMap, _viewTables, "parent_settings","app_lock_configs");
  }

  @Override
  public void clearAllTables() {
    super.assertNotMainThread();
    final SupportSQLiteDatabase _db = super.getOpenHelper().getWritableDatabase();
    try {
      super.beginTransaction();
      _db.execSQL("DELETE FROM `parent_settings`");
      _db.execSQL("DELETE FROM `app_lock_configs`");
      super.setTransactionSuccessful();
    } finally {
      super.endTransaction();
      _db.query("PRAGMA wal_checkpoint(FULL)").close();
      if (!_db.inTransaction()) {
        _db.execSQL("VACUUM");
      }
    }
  }

  @Override
  @NonNull
  protected Map<Class<?>, List<Class<?>>> getRequiredTypeConverters() {
    final HashMap<Class<?>, List<Class<?>>> _typeConvertersMap = new HashMap<Class<?>, List<Class<?>>>();
    _typeConvertersMap.put(ParentSettingDao.class, ParentSettingDao_Impl.getRequiredConverters());
    _typeConvertersMap.put(AppLockConfigDao.class, AppLockConfigDao_Impl.getRequiredConverters());
    return _typeConvertersMap;
  }

  @Override
  @NonNull
  public Set<Class<? extends AutoMigrationSpec>> getRequiredAutoMigrationSpecs() {
    final HashSet<Class<? extends AutoMigrationSpec>> _autoMigrationSpecsSet = new HashSet<Class<? extends AutoMigrationSpec>>();
    return _autoMigrationSpecsSet;
  }

  @Override
  @NonNull
  public List<Migration> getAutoMigrations(
      @NonNull final Map<Class<? extends AutoMigrationSpec>, AutoMigrationSpec> autoMigrationSpecs) {
    final List<Migration> _autoMigrations = new ArrayList<Migration>();
    return _autoMigrations;
  }

  @Override
  public ParentSettingDao parentSettingDao() {
    if (_parentSettingDao != null) {
      return _parentSettingDao;
    } else {
      synchronized(this) {
        if(_parentSettingDao == null) {
          _parentSettingDao = new ParentSettingDao_Impl(this);
        }
        return _parentSettingDao;
      }
    }
  }

  @Override
  public AppLockConfigDao appLockConfigDao() {
    if (_appLockConfigDao != null) {
      return _appLockConfigDao;
    } else {
      synchronized(this) {
        if(_appLockConfigDao == null) {
          _appLockConfigDao = new AppLockConfigDao_Impl(this);
        }
        return _appLockConfigDao;
      }
    }
  }
}
