package com.example.astrodict.ui.fragment;

import com.example.astrodict.R;
import com.example.astrodict.adapter.JournalAdapter;
import com.example.astrodict.data.JournalStore;
import com.example.astrodict.model.JournalEntry;
import com.example.astrodict.ui.JournalEditorActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ListView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import java.util.ArrayList;
import java.util.List;

public class JournalFragment extends Fragment {
    private final List<JournalEntry> entries=new ArrayList<>();
    private JournalAdapter adapter; private ListView list; private View empty;
    @Nullable @Override public View onCreateView(@NonNull LayoutInflater inflater,@Nullable ViewGroup container,@Nullable Bundle state){return inflater.inflate(R.layout.fragment_journal,container,false);}
    @Override public void onViewCreated(@NonNull View v,@Nullable Bundle state){super.onViewCreated(v,state);list=v.findViewById(R.id.lvNhatKy);empty=v.findViewById(R.id.layoutTrongNhatKy);adapter=new JournalAdapter(requireContext(),entries);list.setAdapter(adapter);list.setOnItemClickListener((p,row,pos,id)->open(entries.get(pos).getId()));list.setOnItemLongClickListener((p,row,pos,id)->{new com.google.android.material.dialog.MaterialAlertDialogBuilder(requireContext()).setTitle("Xóa ghi chép?").setMessage("Bạn có muốn xóa ghi chép này không?").setNegativeButton("Hủy",null).setPositiveButton("Xóa",(d,w)->JournalStore.delete(requireContext(),entries.get(pos).getId(),x->load())).show();return true;});v.findViewById(R.id.fabThemNhatKy).setOnClickListener(x->open(0));load();}
    private void open(long id){Intent i=new Intent(requireContext(),JournalEditorActivity.class);i.putExtra("entry_id",id);startActivity(i);}
    @Override public void onResume(){super.onResume();load();}
    private void load(){if(!isAdded())return;JournalStore.getAll(requireContext(),ds->{if(!isAdded()||getView()==null)return;entries.clear();if(ds!=null)entries.addAll(ds);adapter.notifyDataSetChanged();boolean has=!entries.isEmpty();list.setVisibility(has?View.VISIBLE:View.GONE);empty.setVisibility(has?View.GONE:View.VISIBLE);});}
}
