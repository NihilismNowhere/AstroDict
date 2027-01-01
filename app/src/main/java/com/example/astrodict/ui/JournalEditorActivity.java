package com.example.astrodict.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.astrodict.R;
import com.example.astrodict.data.CelestialRepository;
import com.example.astrodict.data.JournalStore;
import com.example.astrodict.data.KetQuaCallback;
import com.example.astrodict.model.CelestialObject;
import com.example.astrodict.model.JournalEntry;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;

public class JournalEditorActivity extends AppCompatActivity {
    private static final String S_ID="entry_id", S_DATE="date", S_IMAGE="image", S_OBJECTS="objects", S_DA_SUA="da_sua";
    private TextInputEditText edtTitle, edtBody;
    private TextView tvDate;
    private LinearLayout selectedBox;
    private View imageFrame;
    private ImageView imageView;
    private long entryId=0;
    private String dateValue, imageUri;
    // true khi người dùng đã thay đổi gì đó mà chưa lưu, dùng để hỏi lại lúc bấm Back.
    private boolean daSua;
    private MaterialButton btnLuu, btnThemAnh;
    // Trình chọn ảnh của Android: chỉ hiện ảnh, chọn được một ảnh, bấm Back là quay lại đây.
    private final ActivityResultLauncher<PickVisualMediaRequest> chonAnh=
            registerForActivityResult(new ActivityResultContracts.PickVisualMedia(),this::nhanAnh);
    private final LinkedHashMap<String,CelestialObject> selected=new LinkedHashMap<>();
    private final List<CelestialObject> allObjects=new ArrayList<>();
    private final SimpleDateFormat dateFormat=new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    @Override protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state); setContentView(R.layout.activity_journal_editor);
        edtTitle=findViewById(R.id.edtTieuDe); edtBody=findViewById(R.id.edtNoiDung);
        tvDate=findViewById(R.id.tvNgayQuanSat); selectedBox=findViewById(R.id.khuThienTheDaChon);
        imageFrame=findViewById(R.id.khungAnh); imageView=findViewById(R.id.imgAnhNhatKy);
        entryId=getIntent().getLongExtra("entry_id",0);
        if(state!=null){ entryId=state.getLong(S_ID,entryId); dateValue=state.getString(S_DATE); imageUri=state.getString(S_IMAGE); daSua=state.getBoolean(S_DA_SUA); ArrayList<String> ids=state.getStringArrayList(S_OBJECTS); if(ids!=null) for(String id:ids) CelestialRepository.timTheoId(id,o->{if(o!=null){selected.put(id,o);renderSelected();}}); }
        if(dateValue==null) dateValue=dateFormat.format(Calendar.getInstance().getTime());
        tvDate.setText("Ngày quan sát: "+dateValue); tvDate.setOnClickListener(v->chooseDate());
        btnLuu=findViewById(R.id.btnLuu); btnThemAnh=findViewById(R.id.btnThemAnh);
        findViewById(R.id.btnThemThienThe).setOnClickListener(v->chooseObjects());
        btnThemAnh.setOnClickListener(v->pickImage());
        findViewById(R.id.btnGoAnh).setOnClickListener(v->{imageUri=null;daSua=true;showImage();});
        btnLuu.setOnClickListener(v->save());
        findViewById(R.id.btnXoa).setOnClickListener(v->confirmDelete());
        if(entryId!=0) findViewById(R.id.btnXoa).setVisibility(View.VISIBLE);
        if(imageUri!=null)showImage();
        getOnBackPressedDispatcher().addCallback(this,new OnBackPressedCallback(true){@Override public void handleOnBackPressed(){if(daSua)hoiTruocKhiThoat();else finish();}});
        if(entryId!=0 && state==null) loadEntry(); else if(entryId==0) setTitle("Ghi chép mới");
        CelestialRepository.taiTatCa(new CelestialRepository.Callback(){@Override public void onLoaded(List<CelestialObject> data){allObjects.clear();allObjects.addAll(data);}@Override public void onError(Exception e){Toast.makeText(JournalEditorActivity.this,"Không tải được danh sách thiên thể",Toast.LENGTH_SHORT).show();}});
    }
    // Gắn ở đây (sau khi Android khôi phục chữ trong ô) để việc khôi phục không bị tính là người dùng sửa.
    @Override protected void onPostCreate(@Nullable Bundle state){
        super.onPostCreate(state);
        TextWatcher theoDoi=new TextWatcher(){
            @Override public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            @Override public void onTextChanged(CharSequence s,int st,int before,int count){daSua=true;}
            @Override public void afterTextChanged(Editable e){}
        };
        edtTitle.addTextChangedListener(theoDoi); edtBody.addTextChangedListener(theoDoi);
    }
    private void hoiTruocKhiThoat(){
        new MaterialAlertDialogBuilder(this).setTitle("Bỏ thay đổi?")
                .setMessage("Ghi chép này chưa được lưu. Nếu thoát, những gì vừa viết sẽ mất.")
                .setNegativeButton("Viết tiếp",null)
                .setPositiveButton("Thoát, không lưu",(d,w)->finish())
                .show();
    }
    private void loadEntry(){ JournalStore.get(this,entryId,e->{if(e==null){finish();return;} edtTitle.setText(e.getTieuDe()); edtBody.setText(e.getNoiDung()); if(e.getNgayQuanSat()!=null&&!e.getNgayQuanSat().isEmpty())dateValue=e.getNgayQuanSat(); tvDate.setText("Ngày quan sát: "+dateValue); imageUri=e.getAnhUri();showImage(); ArrayList<String> ids=new ArrayList<>(e.getObjectIds()); for(String id:ids)CelestialRepository.timTheoId(id,o->{if(o!=null){selected.put(id,o);renderSelected();}}); setTitle("Sửa ghi chép");daSua=false;}); }
    private void chooseDate(){Calendar c=Calendar.getInstance();try{c.setTime(dateFormat.parse(dateValue));}catch(Exception ignored){} DatePickerDialog d=new DatePickerDialog(this,(v,y,m,day)->{Calendar x=Calendar.getInstance();x.set(y,m,day);daSua=true;dateValue=dateFormat.format(x.getTime());tvDate.setText("Ngày quan sát: "+dateValue);},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH));d.getDatePicker().setMaxDate(System.currentTimeMillis());d.show();}
    private void pickImage(){chonAnh.launch(new PickVisualMediaRequest.Builder().setMediaType(ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE).build());}
    private void nhanAnh(@Nullable Uri uri){
        if(uri==null)return; // Đóng trình chọn ảnh mà không chọn gì: giữ nguyên ghi chép.
        // Xin quyền đọc lâu dài để lần mở app sau vẫn xem được ảnh.
        try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}
        imageUri=uri.toString();daSua=true;showImage();
    }
    // Mỗi ghi chép chỉ có một ảnh: đã có ảnh thì chọn ảnh khác sẽ thay ảnh cũ.
    private void showImage(){btnThemAnh.setText(imageUri==null?"Thêm ảnh":"Đổi ảnh");if(imageUri==null){imageFrame.setVisibility(View.GONE);return;}imageFrame.setVisibility(View.VISIBLE);imageView.setImageURI(Uri.parse(imageUri));}
    private void chooseObjects(){if(allObjects.isEmpty()){Toast.makeText(this,"Danh sách thiên thể đang tải, thử lại sau",Toast.LENGTH_SHORT).show();return;} LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(24,12,24,0);EditText search=new EditText(this);search.setSingleLine(true);search.setHint("Tìm thiên thể...");box.addView(search);ListView list=new ListView(this);box.addView(list,new LinearLayout.LayoutParams(-1,520));List<CelestialObject> shown=new ArrayList<>(allObjects);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_multiple_choice);list.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);list.setAdapter(adapter);fillList(adapter,shown);for(int i=0;i<shown.size();i++)list.setItemChecked(i,selected.containsKey(shown.get(i).getId()));search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int st,int c,int a){}public void onTextChanged(CharSequence s,int st,int before,int count){shown.clear();for(CelestialObject o:allObjects)if(o.getTen().toLowerCase(Locale.ROOT).contains(s.toString().toLowerCase(Locale.ROOT))||(o.getTenKhac()!=null&&o.getTenKhac().toLowerCase(Locale.ROOT).contains(s.toString().toLowerCase(Locale.ROOT))))shown.add(o);fillList(adapter,shown);}public void afterTextChanged(Editable e){}});list.setOnItemClickListener((p,v,pos,id)->{CelestialObject o=shown.get(pos);daSua=true;if(selected.containsKey(o.getId()))selected.remove(o.getId());else selected.put(o.getId(),o);renderSelected();});new MaterialAlertDialogBuilder(this).setTitle("Chọn thiên thể").setView(box).setPositiveButton("Xong",(d,w)->renderSelected()).setNegativeButton("Đóng",null).show();}
    private void fillList(ArrayAdapter<String>a,List<CelestialObject> data){a.clear();for(CelestialObject o:data)a.add(o.getTen());a.notifyDataSetChanged();}
    private void renderSelected(){selectedBox.removeAllViews();for(CelestialObject o:selected.values()){LinearLayout row=new LinearLayout(this);row.setOrientation(LinearLayout.HORIZONTAL);TextView name=new TextView(this);name.setText(o.getTen());name.setTextColor(getColor(R.color.text_primary));name.setTextSize(15);name.setPadding(8,12,8,12);name.setOnClickListener(v->startActivity(CelestialDetailActivity.createIntent(this,o)));row.addView(name,new LinearLayout.LayoutParams(0,-2,1));MaterialButton remove=new MaterialButton(this);remove.setText("×");remove.setMinWidth(48);remove.setOnClickListener(v->{selected.remove(o.getId());daSua=true;renderSelected();});row.addView(remove);selectedBox.addView(row);}}
    private void save(){if(!btnLuu.isEnabled())return; // Đang lưu rồi.
        String title=edtTitle.getText()==null?"":edtTitle.getText().toString().trim();String body=edtBody.getText()==null?"":edtBody.getText().toString().trim();if(title.isEmpty()&&body.isEmpty()){Toast.makeText(this,"Ghi chép đang trống nên chưa lưu",Toast.LENGTH_SHORT).show();return;}if(title.isEmpty())title="Quan sát không tên";
        btnLuu.setEnabled(false); // Khóa ngay để bấm nhanh hai lần không tạo ra hai ghi chép.
        JournalStore.save(this,entryId,title,body,dateValue,imageUri,new ArrayList<>(selected.keySet()),new KetQuaCallback<Long>(){
            @Override public void onResult(Long id){Toast.makeText(JournalEditorActivity.this,"Đã lưu ghi chép",Toast.LENGTH_SHORT).show();finish();} // Quay về màn Nhật ký.
            @Override public void onError(Exception e){btnLuu.setEnabled(true);Toast.makeText(JournalEditorActivity.this,"Chưa lưu được, hãy thử lại",Toast.LENGTH_LONG).show();}
        });
    }
    private void confirmDelete(){new MaterialAlertDialogBuilder(this).setTitle("Xóa ghi chép?").setMessage("Bạn có chắc muốn xóa ghi chép này không?").setNegativeButton("Hủy",null).setPositiveButton("Xóa",(d,w)->JournalStore.delete(this,entryId,x->{Toast.makeText(this,"Đã xóa ghi chép",Toast.LENGTH_SHORT).show();finish();})).show();}
    @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);out.putLong(S_ID,entryId);out.putString(S_DATE,dateValue);out.putString(S_IMAGE,imageUri);out.putStringArrayList(S_OBJECTS,new ArrayList<>(selected.keySet()));out.putBoolean(S_DA_SUA,daSua);}
}
