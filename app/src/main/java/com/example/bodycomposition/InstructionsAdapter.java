package com.example.bodycomposition;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseExpandableListAdapter;
import android.widget.TextView;

import java.util.List;
import java.util.Map;

public class InstructionsAdapter extends BaseExpandableListAdapter {

    private Context context;
    private List<String> groupTitles;
    private Map<String, List<String>> childDetails;
    private LayoutInflater inflater;

    public InstructionsAdapter(Context context, List<String> groupTitles, Map<String, List<String>> childDetails) {
        this.context = context;
        this.groupTitles = groupTitles;
        this.childDetails = childDetails;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getGroupCount() {
        return groupTitles.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return childDetails.get(groupTitles.get(groupPosition)).size();
    }

    @Override
    public Object getGroup(int groupPosition) {
        return groupTitles.get(groupPosition);
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {
        return childDetails.get(groupTitles.get(groupPosition)).get(childPosition);
    }

    @Override
    public long getGroupId(int groupPosition) {
        return groupPosition;
    }

    @Override
    public long getChildId(int groupPosition, int childPosition) {
        return childPosition;
    }

    @Override
    public boolean hasStableIds() {
        return false;
    }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.instruction_group_item, parent, false);
        }

        TextView tvGroupTitle = convertView.findViewById(R.id.tvGroupTitle);
        tvGroupTitle.setText(groupTitles.get(groupPosition));

        return convertView;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.instruction_child_item, parent, false);
        }

        TextView tvChildDetail = convertView.findViewById(R.id.tvChildDetail);
        tvChildDetail.setText(childDetails.get(groupTitles.get(groupPosition)).get(childPosition));

        return convertView;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) {
        return false;
    }
}