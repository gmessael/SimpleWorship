package com.simpleworship.app.data.local;

import android.database.Cursor;
import android.os.CancellationSignal;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.room.CoroutinesRoom;
import androidx.room.EntityInsertionAdapter;
import androidx.room.RoomDatabase;
import androidx.room.RoomSQLiteQuery;
import androidx.room.SharedSQLiteStatement;
import androidx.room.util.CursorUtil;
import androidx.room.util.DBUtil;
import androidx.sqlite.db.SupportSQLiteStatement;
import java.lang.Class;
import java.lang.Exception;
import java.lang.Integer;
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
public final class BibleDao_Impl implements BibleDao {
  private final RoomDatabase __db;

  private final EntityInsertionAdapter<BibleVerseEntity> __insertionAdapterOfBibleVerseEntity;

  private final SharedSQLiteStatement __preparedStmtOfClearAll;

  public BibleDao_Impl(@NonNull final RoomDatabase __db) {
    this.__db = __db;
    this.__insertionAdapterOfBibleVerseEntity = new EntityInsertionAdapter<BibleVerseEntity>(__db) {
      @Override
      @NonNull
      protected String createQuery() {
        return "INSERT OR REPLACE INTO `bible_verses` (`id`,`bookNumber`,`bookName`,`bookAbbrev`,`chapter`,`verse`,`text`) VALUES (nullif(?, 0),?,?,?,?,?,?)";
      }

      @Override
      protected void bind(@NonNull final SupportSQLiteStatement statement,
          @NonNull final BibleVerseEntity entity) {
        statement.bindLong(1, entity.getId());
        statement.bindLong(2, entity.getBookNumber());
        statement.bindString(3, entity.getBookName());
        statement.bindString(4, entity.getBookAbbrev());
        statement.bindLong(5, entity.getChapter());
        statement.bindLong(6, entity.getVerse());
        statement.bindString(7, entity.getText());
      }
    };
    this.__preparedStmtOfClearAll = new SharedSQLiteStatement(__db) {
      @Override
      @NonNull
      public String createQuery() {
        final String _query = "DELETE FROM bible_verses";
        return _query;
      }
    };
  }

  @Override
  public Object insertAll(final List<BibleVerseEntity> verses,
      final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        __db.beginTransaction();
        try {
          __insertionAdapterOfBibleVerseEntity.insert(verses);
          __db.setTransactionSuccessful();
          return Unit.INSTANCE;
        } finally {
          __db.endTransaction();
        }
      }
    }, $completion);
  }

  @Override
  public Object clearAll(final Continuation<? super Unit> $completion) {
    return CoroutinesRoom.execute(__db, true, new Callable<Unit>() {
      @Override
      @NonNull
      public Unit call() throws Exception {
        final SupportSQLiteStatement _stmt = __preparedStmtOfClearAll.acquire();
        try {
          __db.beginTransaction();
          try {
            _stmt.executeUpdateDelete();
            __db.setTransactionSuccessful();
            return Unit.INSTANCE;
          } finally {
            __db.endTransaction();
          }
        } finally {
          __preparedStmtOfClearAll.release(_stmt);
        }
      }
    }, $completion);
  }

  @Override
  public Object count(final Continuation<? super Integer> $completion) {
    final String _sql = "SELECT COUNT(*) FROM bible_verses";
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

  @Override
  public Flow<List<String>> observeBooks() {
    final String _sql = "SELECT DISTINCT bookName FROM bible_verses ORDER BY bookNumber ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 0);
    return CoroutinesRoom.createFlow(__db, false, new String[] {"bible_verses"}, new Callable<List<String>>() {
      @Override
      @NonNull
      public List<String> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<String> _result = new ArrayList<String>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final String _item;
            _item = _cursor.getString(0);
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
  public Object getChaptersForBook(final String bookName,
      final Continuation<? super List<Integer>> $completion) {
    final String _sql = "SELECT DISTINCT chapter FROM bible_verses WHERE bookName = ? ORDER BY chapter ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 1);
    int _argIndex = 1;
    _statement.bindString(_argIndex, bookName);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<Integer>>() {
      @Override
      @NonNull
      public List<Integer> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final List<Integer> _result = new ArrayList<Integer>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final Integer _item;
            _item = _cursor.getInt(0);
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
  public Object getVerses(final String bookName, final int chapter,
      final Continuation<? super List<BibleVerseEntity>> $completion) {
    final String _sql = "SELECT * FROM bible_verses WHERE bookName = ? AND chapter = ? ORDER BY verse ASC";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, bookName);
    _argIndex = 2;
    _statement.bindLong(_argIndex, chapter);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<BibleVerseEntity>>() {
      @Override
      @NonNull
      public List<BibleVerseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBookNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "bookNumber");
          final int _cursorIndexOfBookName = CursorUtil.getColumnIndexOrThrow(_cursor, "bookName");
          final int _cursorIndexOfBookAbbrev = CursorUtil.getColumnIndexOrThrow(_cursor, "bookAbbrev");
          final int _cursorIndexOfChapter = CursorUtil.getColumnIndexOrThrow(_cursor, "chapter");
          final int _cursorIndexOfVerse = CursorUtil.getColumnIndexOrThrow(_cursor, "verse");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final List<BibleVerseEntity> _result = new ArrayList<BibleVerseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BibleVerseEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpBookNumber;
            _tmpBookNumber = _cursor.getInt(_cursorIndexOfBookNumber);
            final String _tmpBookName;
            _tmpBookName = _cursor.getString(_cursorIndexOfBookName);
            final String _tmpBookAbbrev;
            _tmpBookAbbrev = _cursor.getString(_cursorIndexOfBookAbbrev);
            final int _tmpChapter;
            _tmpChapter = _cursor.getInt(_cursorIndexOfChapter);
            final int _tmpVerse;
            _tmpVerse = _cursor.getInt(_cursorIndexOfVerse);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            _item = new BibleVerseEntity(_tmpId,_tmpBookNumber,_tmpBookName,_tmpBookAbbrev,_tmpChapter,_tmpVerse,_tmpText);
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
  public Object findFirstBookMatch(final String query,
      final Continuation<? super BibleVerseEntity> $completion) {
    final String _sql = "\n"
            + "        SELECT * FROM bible_verses\n"
            + "        WHERE LOWER(bookName) LIKE LOWER(?) || '%'\n"
            + "           OR LOWER(bookAbbrev) = LOWER(?)\n"
            + "        ORDER BY bookNumber ASC, chapter ASC, verse ASC\n"
            + "        LIMIT 1\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<BibleVerseEntity>() {
      @Override
      @Nullable
      public BibleVerseEntity call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBookNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "bookNumber");
          final int _cursorIndexOfBookName = CursorUtil.getColumnIndexOrThrow(_cursor, "bookName");
          final int _cursorIndexOfBookAbbrev = CursorUtil.getColumnIndexOrThrow(_cursor, "bookAbbrev");
          final int _cursorIndexOfChapter = CursorUtil.getColumnIndexOrThrow(_cursor, "chapter");
          final int _cursorIndexOfVerse = CursorUtil.getColumnIndexOrThrow(_cursor, "verse");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final BibleVerseEntity _result;
          if (_cursor.moveToFirst()) {
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpBookNumber;
            _tmpBookNumber = _cursor.getInt(_cursorIndexOfBookNumber);
            final String _tmpBookName;
            _tmpBookName = _cursor.getString(_cursorIndexOfBookName);
            final String _tmpBookAbbrev;
            _tmpBookAbbrev = _cursor.getString(_cursorIndexOfBookAbbrev);
            final int _tmpChapter;
            _tmpChapter = _cursor.getInt(_cursorIndexOfChapter);
            final int _tmpVerse;
            _tmpVerse = _cursor.getInt(_cursorIndexOfVerse);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            _result = new BibleVerseEntity(_tmpId,_tmpBookNumber,_tmpBookName,_tmpBookAbbrev,_tmpChapter,_tmpVerse,_tmpText);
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
  public Object searchVerses(final String query,
      final Continuation<? super List<BibleVerseEntity>> $completion) {
    final String _sql = "\n"
            + "        SELECT * FROM bible_verses\n"
            + "        WHERE text LIKE '%' || ? || '%'\n"
            + "           OR bookName LIKE '%' || ? || '%'\n"
            + "        ORDER BY bookNumber ASC, chapter ASC, verse ASC\n"
            + "        LIMIT 30\n"
            + "        ";
    final RoomSQLiteQuery _statement = RoomSQLiteQuery.acquire(_sql, 2);
    int _argIndex = 1;
    _statement.bindString(_argIndex, query);
    _argIndex = 2;
    _statement.bindString(_argIndex, query);
    final CancellationSignal _cancellationSignal = DBUtil.createCancellationSignal();
    return CoroutinesRoom.execute(__db, false, _cancellationSignal, new Callable<List<BibleVerseEntity>>() {
      @Override
      @NonNull
      public List<BibleVerseEntity> call() throws Exception {
        final Cursor _cursor = DBUtil.query(__db, _statement, false, null);
        try {
          final int _cursorIndexOfId = CursorUtil.getColumnIndexOrThrow(_cursor, "id");
          final int _cursorIndexOfBookNumber = CursorUtil.getColumnIndexOrThrow(_cursor, "bookNumber");
          final int _cursorIndexOfBookName = CursorUtil.getColumnIndexOrThrow(_cursor, "bookName");
          final int _cursorIndexOfBookAbbrev = CursorUtil.getColumnIndexOrThrow(_cursor, "bookAbbrev");
          final int _cursorIndexOfChapter = CursorUtil.getColumnIndexOrThrow(_cursor, "chapter");
          final int _cursorIndexOfVerse = CursorUtil.getColumnIndexOrThrow(_cursor, "verse");
          final int _cursorIndexOfText = CursorUtil.getColumnIndexOrThrow(_cursor, "text");
          final List<BibleVerseEntity> _result = new ArrayList<BibleVerseEntity>(_cursor.getCount());
          while (_cursor.moveToNext()) {
            final BibleVerseEntity _item;
            final long _tmpId;
            _tmpId = _cursor.getLong(_cursorIndexOfId);
            final int _tmpBookNumber;
            _tmpBookNumber = _cursor.getInt(_cursorIndexOfBookNumber);
            final String _tmpBookName;
            _tmpBookName = _cursor.getString(_cursorIndexOfBookName);
            final String _tmpBookAbbrev;
            _tmpBookAbbrev = _cursor.getString(_cursorIndexOfBookAbbrev);
            final int _tmpChapter;
            _tmpChapter = _cursor.getInt(_cursorIndexOfChapter);
            final int _tmpVerse;
            _tmpVerse = _cursor.getInt(_cursorIndexOfVerse);
            final String _tmpText;
            _tmpText = _cursor.getString(_cursorIndexOfText);
            _item = new BibleVerseEntity(_tmpId,_tmpBookNumber,_tmpBookName,_tmpBookAbbrev,_tmpChapter,_tmpVerse,_tmpText);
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
