package com.parentingcontrol.data.dao;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import com.parentingcontrol.data.database.Converters;
import com.parentingcontrol.data.model.AppLockConfig;
import com.parentingcontrol.data.model.TimeRange;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@SuppressWarnings({"unchecked", "deprecation"})
public final class AppLockConfigDao_Impl implements AppLockConfigDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<AppLockConfig> __insertionAdapterOfAppLockConfig;

  private final Converters __converters = new Converters();

  private final EntityDeletionOrUpdateAdapter<AppLockConfig> __deletionAdapterOfAppLockConfig;

  public AppLockConfigDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfAppLockConfig = new EntityInsertionAdapter<AppLockConfig>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `app_lock_configs` (`packageName`,`appName`,`isLocked`,`dailyLimitMinutes`,`lockedTimeSlots`,`temporaryBypassUntil`) VALUES (?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppLockConfig entity) {
        if (entity.getPackageName() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getPackageName());
        }
        if (entity.getAppName() == null) {
          statement.bindNull(2);
        } else {
          statement.bindString(2, entity.getAppName());
        }
        final int _tmp = entity.isLocked() ? 1 : 0;
        statement.bindLong(3, _tmp);
        statement.bindLong(4, entity.getDailyLimitMinutes());
        final String _tmp_1 = __converters.fromTimeRangeList(entity.getLockedTimeSlots());
        if (_tmp_1 == null) {
          statement.bindNull(5);
        } else {
          statement.bindString(5, _tmp_1);
        }
        statement.bindLong(6, entity.getTemporaryBypassUntil());
      }
    };
    this.__deletionAdapterOfAppLockConfig = new EntityDeletionOrUpdateAdapter<AppLockConfig>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `app_lock_configs` WHERE `packageName` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final AppLockConfig entity) {
        if (entity.getPackageName() == null) {
          statement.bindNull(1);
        } else {
          statement.bindString(1, entity.getPackageName());
        }
      }
    };
  }

  @Override
  public Object saveConfig(final AppLockConfig config,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAppLockConfig.insert(config);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object saveConfigs(final List<AppLockConfig> configs,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfAppLockConfig.insert(configs);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object deleteConfig(final AppLockConfig config,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfAppLockConfig.handle(config);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<AppLockConfig>> getAllConfigsFlow() {
    final String _sql = "SELECT * FROM app_lock_configs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"app_lock_configs"}, new Callable<List<AppLockConfig>>() {
      @Override
      @NonNull
      public List<AppLockConfig> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfIsLocked = CursorUtil.getColumnIndexOrThrow(_cursor, "isLocked");
          final int _cursorIndexOfDailyLimitMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "dailyLimitMinutes");
          final int _cursorIndexOfLockedTimeSlots = CursorUtil.getColumnIndexOrThrow(_cursor, "lockedTimeSlots");
          final int _cursorIndexOfTemporaryBypassUntil = CursorUtil.getColumnIndexOrThrow(_cursor, "temporaryBypassUntil");
          final List<AppLockConfig> _result = new ArrayList<AppLockConfig>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AppLockConfig _item;
            final String _tmpPackageName;
            if (_cursor.isNull(_cursorIndexOfPackageName)) {
              _tmpPackageName = null;
            } else {
              _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            }
            final String _tmpAppName;
            if (_cursor.isNull(_cursorIndexOfAppName)) {
              _tmpAppName = null;
            } else {
              _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            }
            final boolean _tmpIsLocked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLocked);
            _tmpIsLocked = _tmp != 0;
            final int _tmpDailyLimitMinutes;
            _tmpDailyLimitMinutes = _cursor.getInt(_cursorIndexOfDailyLimitMinutes);
            final List<TimeRange> _tmpLockedTimeSlots;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfLockedTimeSlots)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfLockedTimeSlots);
            }
            _tmpLockedTimeSlots = __converters.toTimeRangeList(_tmp_1);
            final long _tmpTemporaryBypassUntil;
            _tmpTemporaryBypassUntil = _cursor.getLong(_cursorIndexOfTemporaryBypassUntil);
            _item = new AppLockConfig(_tmpPackageName,_tmpAppName,_tmpIsLocked,_tmpDailyLimitMinutes,_tmpLockedTimeSlots,_tmpTemporaryBypassUntil);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getAllConfigs(final Continuation<? super List<AppLockConfig>> $completion) {
    final String _sql = "SELECT * FROM app_lock_configs";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AppLockConfig>>() {
      @Override
      @NonNull
      public List<AppLockConfig> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfIsLocked = CursorUtil.getColumnIndexOrThrow(_cursor, "isLocked");
          final int _cursorIndexOfDailyLimitMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "dailyLimitMinutes");
          final int _cursorIndexOfLockedTimeSlots = CursorUtil.getColumnIndexOrThrow(_cursor, "lockedTimeSlots");
          final int _cursorIndexOfTemporaryBypassUntil = CursorUtil.getColumnIndexOrThrow(_cursor, "temporaryBypassUntil");
          final List<AppLockConfig> _result = new ArrayList<AppLockConfig>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AppLockConfig _item;
            final String _tmpPackageName;
            if (_cursor.isNull(_cursorIndexOfPackageName)) {
              _tmpPackageName = null;
            } else {
              _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            }
            final String _tmpAppName;
            if (_cursor.isNull(_cursorIndexOfAppName)) {
              _tmpAppName = null;
            } else {
              _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            }
            final boolean _tmpIsLocked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLocked);
            _tmpIsLocked = _tmp != 0;
            final int _tmpDailyLimitMinutes;
            _tmpDailyLimitMinutes = _cursor.getInt(_cursorIndexOfDailyLimitMinutes);
            final List<TimeRange> _tmpLockedTimeSlots;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfLockedTimeSlots)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfLockedTimeSlots);
            }
            _tmpLockedTimeSlots = __converters.toTimeRangeList(_tmp_1);
            final long _tmpTemporaryBypassUntil;
            _tmpTemporaryBypassUntil = _cursor.getLong(_cursorIndexOfTemporaryBypassUntil);
            _item = new AppLockConfig(_tmpPackageName,_tmpAppName,_tmpIsLocked,_tmpDailyLimitMinutes,_tmpLockedTimeSlots,_tmpTemporaryBypassUntil);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Object getConfig(final String packageName,
      final Continuation<? super AppLockConfig> $completion) {
    final String _sql = "SELECT * FROM app_lock_configs WHERE packageName = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (packageName == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, packageName);
    }
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<AppLockConfig>() {
      @Override
      @Nullable
      public AppLockConfig call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfIsLocked = CursorUtil.getColumnIndexOrThrow(_cursor, "isLocked");
          final int _cursorIndexOfDailyLimitMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "dailyLimitMinutes");
          final int _cursorIndexOfLockedTimeSlots = CursorUtil.getColumnIndexOrThrow(_cursor, "lockedTimeSlots");
          final int _cursorIndexOfTemporaryBypassUntil = CursorUtil.getColumnIndexOrThrow(_cursor, "temporaryBypassUntil");
          final AppLockConfig _result;
          if (_cursor.moveToFirst()) {
            final String _tmpPackageName;
            if (_cursor.isNull(_cursorIndexOfPackageName)) {
              _tmpPackageName = null;
            } else {
              _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            }
            final String _tmpAppName;
            if (_cursor.isNull(_cursorIndexOfAppName)) {
              _tmpAppName = null;
            } else {
              _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            }
            final boolean _tmpIsLocked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLocked);
            _tmpIsLocked = _tmp != 0;
            final int _tmpDailyLimitMinutes;
            _tmpDailyLimitMinutes = _cursor.getInt(_cursorIndexOfDailyLimitMinutes);
            final List<TimeRange> _tmpLockedTimeSlots;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfLockedTimeSlots)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfLockedTimeSlots);
            }
            _tmpLockedTimeSlots = __converters.toTimeRangeList(_tmp_1);
            final long _tmpTemporaryBypassUntil;
            _tmpTemporaryBypassUntil = _cursor.getLong(_cursorIndexOfTemporaryBypassUntil);
            _result = new AppLockConfig(_tmpPackageName,_tmpAppName,_tmpIsLocked,_tmpDailyLimitMinutes,_tmpLockedTimeSlots,_tmpTemporaryBypassUntil);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<AppLockConfig> getConfigFlow(final String packageName) {
    final String _sql = "SELECT * FROM app_lock_configs WHERE packageName = ? LIMIT 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    if (packageName == null) {
      _statement.bindNull(_argIndex);
    } else {
      _statement.bindString(_argIndex, packageName);
    }
    return CoroutinesRoom.createFlow(__db, false, new String[] {"app_lock_configs"}, new Callable<AppLockConfig>() {
      @Override
      @Nullable
      public AppLockConfig call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfIsLocked = CursorUtil.getColumnIndexOrThrow(_cursor, "isLocked");
          final int _cursorIndexOfDailyLimitMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "dailyLimitMinutes");
          final int _cursorIndexOfLockedTimeSlots = CursorUtil.getColumnIndexOrThrow(_cursor, "lockedTimeSlots");
          final int _cursorIndexOfTemporaryBypassUntil = CursorUtil.getColumnIndexOrThrow(_cursor, "temporaryBypassUntil");
          final AppLockConfig _result;
          if (_cursor.moveToFirst()) {
            final String _tmpPackageName;
            if (_cursor.isNull(_cursorIndexOfPackageName)) {
              _tmpPackageName = null;
            } else {
              _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            }
            final String _tmpAppName;
            if (_cursor.isNull(_cursorIndexOfAppName)) {
              _tmpAppName = null;
            } else {
              _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            }
            final boolean _tmpIsLocked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLocked);
            _tmpIsLocked = _tmp != 0;
            final int _tmpDailyLimitMinutes;
            _tmpDailyLimitMinutes = _cursor.getInt(_cursorIndexOfDailyLimitMinutes);
            final List<TimeRange> _tmpLockedTimeSlots;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfLockedTimeSlots)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfLockedTimeSlots);
            }
            _tmpLockedTimeSlots = __converters.toTimeRangeList(_tmp_1);
            final long _tmpTemporaryBypassUntil;
            _tmpTemporaryBypassUntil = _cursor.getLong(_cursorIndexOfTemporaryBypassUntil);
            _result = new AppLockConfig(_tmpPackageName,_tmpAppName,_tmpIsLocked,_tmpDailyLimitMinutes,_tmpLockedTimeSlots,_tmpTemporaryBypassUntil);
          } else {
            _result = null;
          }
          return _result;
        } finally {
          _cursor.close();
        }
      }

      @Override
      protected void finalize() {
        _statement.release();
      }
    });
  }

  @Override
  public Object getLockedConfigs(final Continuation<? super List<AppLockConfig>> $completion) {
    final String _sql = "SELECT * FROM app_lock_configs WHERE isLocked = 1";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<AppLockConfig>>() {
      @Override
      @NonNull
      public List<AppLockConfig> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfPackageName = CursorUtil.getColumnIndexOrThrow(_cursor, "packageName");
          final int _cursorIndexOfAppName = CursorUtil.getColumnIndexOrThrow(_cursor, "appName");
          final int _cursorIndexOfIsLocked = CursorUtil.getColumnIndexOrThrow(_cursor, "isLocked");
          final int _cursorIndexOfDailyLimitMinutes = CursorUtil.getColumnIndexOrThrow(_cursor, "dailyLimitMinutes");
          final int _cursorIndexOfLockedTimeSlots = CursorUtil.getColumnIndexOrThrow(_cursor, "lockedTimeSlots");
          final int _cursorIndexOfTemporaryBypassUntil = CursorUtil.getColumnIndexOrThrow(_cursor, "temporaryBypassUntil");
          final List<AppLockConfig> _result = new ArrayList<AppLockConfig>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final AppLockConfig _item;
            final String _tmpPackageName;
            if (_cursor.isNull(_cursorIndexOfPackageName)) {
              _tmpPackageName = null;
            } else {
              _tmpPackageName = _cursor.getString(_cursorIndexOfPackageName);
            }
            final String _tmpAppName;
            if (_cursor.isNull(_cursorIndexOfAppName)) {
              _tmpAppName = null;
            } else {
              _tmpAppName = _cursor.getString(_cursorIndexOfAppName);
            }
            final boolean _tmpIsLocked;
            final int _tmp;
            _tmp = _cursor.getInt(_cursorIndexOfIsLocked);
            _tmpIsLocked = _tmp != 0;
            final int _tmpDailyLimitMinutes;
            _tmpDailyLimitMinutes = _cursor.getInt(_cursorIndexOfDailyLimitMinutes);
            final List<TimeRange> _tmpLockedTimeSlots;
            final String _tmp_1;
            if (_cursor.isNull(_cursorIndexOfLockedTimeSlots)) {
              _tmp_1 = null;
            } else {
              _tmp_1 = _cursor.getString(_cursorIndexOfLockedTimeSlots);
            }
            _tmpLockedTimeSlots = __converters.toTimeRangeList(_tmp_1);
            final long _tmpTemporaryBypassUntil;
            _tmpTemporaryBypassUntil = _cursor.getLong(_cursorIndexOfTemporaryBypassUntil);
            _item = new AppLockConfig(_tmpPackageName,_tmpAppName,_tmpIsLocked,_tmpDailyLimitMinutes,_tmpLockedTimeSlots,_tmpTemporaryBypassUntil);
            _result.add(_item);
          }
          return _result;
        } finally {
          _cursor.close();
          _statement.release();
        }
      }
    }, $completion);
  }

  @NonNull
  public static List<Class<?>> getRequiredConverters() {
    return Collections.emptyList();
  }
}
