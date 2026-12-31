package com.lethinhyennhi.adapter;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.lethinhyennhi.models.Category;
import com.lethinhyennhi.talent_k24411.R;

public class CategoryAdapter extends ArrayAdapter<Category>
{
    Activity context;
    int resource;
    public CategoryAdapter(@NonNull Activity context, int resource) {
        super(context, resource);
        this.context=context;
        this.resource=resource;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        LayoutInflater inflater=context.getLayoutInflater();
        View category_item=inflater.inflate(resource,null);
        TextView txtCateId=category_item.findViewById(R.id.txtCateId);
        TextView txtCateName=category_item.findViewById(R.id.txtCateName);
        //get Category Object at position
        Category cate=getItem(position);
        txtCateId.setText(cate.getCateId()+"");
        txtCateName.setText(cate.getCateName());
        return category_item;
    }
}
