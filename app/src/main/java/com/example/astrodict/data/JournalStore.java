package com.example.astrodict.data;

import android.content.Context;
import androidx.annotation.Nullable;
import com.example.astrodict.data.db.DatabaseProvider;
import com.example.astrodict.data.db.entity.JournalEntryEntity;
import com.example.astrodict.data.db.entity.JournalObjectEntity;
import com.example.astrodict.model.JournalEntry;
import java.util.ArrayList;
import java.util.List;

public final class JournalStore {
    private JournalStore() {}
    public static void getAll(Context c, KetQuaCallback<List<JournalEntry>> cb) {
        DatabaseProvider.khoiTao(c); DatabaseProvider.chay(db -> { List<JournalEntry> out=new ArrayList<>(); for(JournalEntryEntity e:db.journalDao().layTatCa()) out.add(tuEntity(e,db.journalDao().layThienThe(e.id))); return out; },cb);
    }
    public static void get(Context c,long id,KetQuaCallback<JournalEntry> cb) { DatabaseProvider.khoiTao(c); DatabaseProvider.chay(db -> { JournalEntryEntity e=null; for(JournalEntryEntity x:db.journalDao().layTatCa()) if(x.id==id){e=x;break;} return e==null?null:tuEntity(e,db.journalDao().layThienThe(id)); },cb); }
    public static void add(Context c,String title,String body,@Nullable KetQuaCallback<Long> cb) { save(c,0,title,body,java.text.DateFormat.getDateInstance().format(new java.util.Date()),null,new ArrayList<>(),cb); }
    public static void save(Context c,long id,String title,String body,String date,@Nullable String image,List<String> ids,@Nullable KetQuaCallback<Long> cb) {
        DatabaseProvider.khoiTao(c); DatabaseProvider.chay(db -> db.runInTransaction(() -> { JournalEntryEntity e=new JournalEntryEntity(); e.id=id; e.tieuDe=title; e.noiDung=body; e.thoiGian=id==0?System.currentTimeMillis():layThoiGian(db,id); e.ngayQuanSat=date; e.anhUri=image; e.objectId=ids==null||ids.isEmpty()?null:ids.get(0); long saved; if(id==0){saved=db.journalDao().them(e);}else{db.journalDao().capNhat(e);saved=id;} db.journalDao().xoaLienKet(saved); if(ids!=null&&!ids.isEmpty()){List<JournalObjectEntity> links=new ArrayList<>(); for(String oid:ids){JournalObjectEntity link=new JournalObjectEntity();link.entryId=saved;link.objectId=oid;links.add(link);} db.journalDao().themLienKet(links);} return saved; }),cb);
    }
    private static long layThoiGian(com.example.astrodict.data.db.AppDatabase db,long id){for(JournalEntryEntity e:db.journalDao().layTatCa())if(e.id==id)return e.thoiGian;return System.currentTimeMillis();}
    public static void update(Context c,JournalEntry e,@Nullable KetQuaCallback<Void> cb){ save(c,e.getId(),e.getTieuDe(),e.getNoiDung(),e.getNgayQuanSat(),e.getAnhUri(),e.getObjectIds(),id-> {if(cb!=null)cb.onResult(null);}); }
    public static void delete(Context c,long id,@Nullable KetQuaCallback<Void> cb){DatabaseProvider.khoiTao(c);DatabaseProvider.chay(db->{db.journalDao().xoa(id);return null;},cb);}
    public static void clear(Context c,@Nullable KetQuaCallback<Void> cb){DatabaseProvider.khoiTao(c);DatabaseProvider.chay(db->{db.journalDao().xoaTatCa();return null;},cb);}
    public static void count(Context c,KetQuaCallback<Integer> cb){DatabaseProvider.khoiTao(c);DatabaseProvider.chay(db->db.journalDao().dem(),cb);}
    private static JournalEntry tuEntity(JournalEntryEntity e,List<String> ids){return new JournalEntry(e.id,e.tieuDe,e.noiDung,e.thoiGian,e.objectId,e.ngayQuanSat,e.anhUri,ids);}
}
