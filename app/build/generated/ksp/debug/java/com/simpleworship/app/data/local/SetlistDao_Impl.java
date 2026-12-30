package com.simpleworship.app.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityDeletionOrUpdateAdapter;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
import java.lang.Long;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.lang.SuppressWarnings;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import javax.annotation.processing.Generated;
import kotlin.Unit;
import kotlin.coroutines.Continuation;
import kotlinx.coroutines.flow.Flow;

@Generated("androidx.room.RoomProcessor")
@SuppressWarnings({"unchecked", "deprecation"})
public final class SetlistDao_Impl implements SetlistDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<SetlistItemEntity> __insertionAdapterOfSetlistItemEntity;

  private final EntityDeletionOrUpdateAdapter<SetlistItemEntity> __deletionAdapterOfSetlistItemEntity;

  private final EntityDeletionOrUpdateAdapter<SetlistItemEntity> __updateAdapterOfSetlistItemEntity;

  public SetlistDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfSetlistItemEntity = new EntityInsertionAdapter<SetlistItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `setlist_items` (`id`,`orderIndex`,`type`,`refId`,`title`,`subtitle`,`slidesJson`,`styleJson`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SetlistItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getOrderIndex());
        statement.bindString(3, entity.getType());
        statement.bindLong(4, entity.getRefId());
        statement.bindString(5, entity.getTitle());
        statement.bindString(6, entity.getSubtitle());
        statement.bindString(7, entity.getSlidesJson());
        statement.bindString(8, entity.getStyleJson());
      }
    };
    this.__deletionAdapterOfSetlistItemEntity = new EntityDeletionOrUpdateAdapter<SetlistItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "DELETE FROM `setlist_items` WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SetlistItemEntity entity) {
        statement.bindLong(1, entity.getId());
      }
    };
    this.__updateAdapterOfSetlistItemEntity = new EntityDeletionOrUpdateAdapter<SetlistItemEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "UPDATE OR ABORT `setlist_items` SET `id` = ?,`orderIndex` = ?,`type` = ?,`refId` = ?,`title` = ?,`subtitle` = ?,`slidesJson` = ?,`styleJson` = ? WHERE `id` = ?";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final SetlistItemEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getOrderIndex());
        statement.bindString(3, entity.getType());
        statement.bindLong(4, entity.getRefId());
        statement.bindString(5, entity.getTitle());
        statement.bindString(6, entity.getSubtitle());
        statement.bindString(7, entity.getSlidesJson());
        statement.bindString(8, entity.getStyleJson());
        statement.bindLong(9, entity.getId());
      }
    };
  }

  @Override
  public Object insert(final SetlistItemEntity item, final Continuation<? super Long> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Long>() {
      @Override
      @NonNull
      public Long call() throws Exception {
        __db.beginTransaction();
        try {
          final Long _result = __insertionAdapterOfSetlistItemEntity.insertAndReturnId(item);
          __db.setTransactionSuccessful();
          return _result;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object insertAll(final List<SetlistItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfSetlistItemEntity.insert(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object delete(final SetlistItemEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __deletionAdapterOfSetlistItemEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object update(final SetlistItemEntity item, final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSetlistItemEntity.handle(item);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object updateAll(final List<SetlistItemEntity> items,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __updateAdapterOfSetlistItemEntity.handleMultiple(items);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Flow<List<SetlistItemEntity>> observeAll() {
    final String _sql = "SELECT * FROM setlist_items ORDER BY orderIndex ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"setlist_items"}, new Callable<List<SetlistItemEntity>>() {
      @Override
      @NonNull
      public List<SetlistItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfRefId = CursorUtil.getColumnIndexOrThrow(_cursor, "refId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSubtitle = CursorUtil.getColumnIndexOrThrow(_cursor, "subtitle");
          final int _cursorIndexOfSlidesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "slidesJson");
          final int _cursorIndexOfStyleJson = CursorUtil.getColumnIndexOrThrow(_cursor, "styleJson");
          final List<SetlistItemEntity> _result = new ArrayList<SetlistItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SetlistItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpOrderIndex;
            _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final long _tmpRefId;
            _tmpRefId = _cursor.getLong(_cursorIndexOfRefId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSubtitle;
            _tmpSubtitle = _cursor.getString(_cursorIndexOfSubtitle);
            final String _tmpSlidesJson;
            _tmpSlidesJson = _cursor.getString(_cursorIndexOfSlidesJson);
            final String _tmpStyleJson;
            _tmpStyleJson = _cursor.getString(_cursorIndexOfStyleJson);
            _item = new SetlistItemEntity(_tmpId,_tmpOrderIndex,_tmpType,_tmpRefId,_tmpTitle,_tmpSubtitle,_tmpSlidesJson,_tmpStyleJson);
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
  public Object getAll(final Continuation<? super List<SetlistItemEntity>> $completion) {
    final String _sql = "SELECT * FROM setlist_items ORDER BY orderIndex ASC, id ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<SetlistItemEntity>>() {
      @Override
      @NonNull
      public List<SetlistItemEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfOrderIndex = CursorUtil.getColumnIndexOrThrow(_cursor, "orderIndex");
          final int _cursorIndexOfType = CursorUtil.getColumnIndexOrThrow(_cursor, "type");
          final int _cursorIndexOfRefId = CursorUtil.getColumnIndexOrThrow(_cursor, "refId");
          final int _cursorIndexOfTitle = CursorUtil.getColumnIndexOrThrow(_cursor, "title");
          final int _cursorIndexOfSubtitle = CursorUtil.getColumnIndexOrThrow(_cursor, "subtitle");
          final int _cursorIndexOfSlidesJson = CursorUtil.getColumnIndexOrThrow(_cursor, "slidesJson");
          final int _cursorIndexOfStyleJson = CursorUtil.getColumnIndexOrThrow(_cursor, "styleJson");
          final List<SetlistItemEntity> _result = new ArrayList<SetlistItemEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final SetlistItemEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpOrderIndex;
            _tmpOrderIndex = _cursor.getInt(_cursorIndexOfOrderIndex);
            final String _tmpType;
            _tmpType = _cursor.getString(_cursorIndexOfType);
            final long _tmpRefId;
            _tmpRefId = _cursor.getLong(_cursorIndexOfRefId);
            final String _tmpTitle;
            _tmpTitle = _cursor.getString(_cursorIndexOfTitle);
            final String _tmpSubtitle;
            _tmpSubtitle = _cursor.getString(_cursorIndexOfSubtitle);
            final String _tmpSlidesJson;
            _tmpSlidesJson = _cursor.getString(_cursorIndexOfSlidesJson);
            final String _tmpStyleJson;
            _tmpStyleJson = _cursor.getString(_cursorIndexOfStyleJson);
            _item = new SetlistItemEntity(_tmpId,_tmpOrderIndex,_tmpType,_tmpRefId,_tmpTitle,_tmpSubtitle,_tmpSlidesJson,_tmpStyleJson);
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
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM setlist_items";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<Integer>() {
      @Override
      @NonNull
      public Integer call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final Integer _result;
          if (_cursor.moveToFirst()) {
            final int _tmp;
            _tmp = _cursor.getInt(0);
            _result = _tmp;
          } else {
            _result = 0;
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
