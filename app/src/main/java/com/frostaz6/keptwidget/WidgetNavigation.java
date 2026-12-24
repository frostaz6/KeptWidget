package com.frostaz6.keptwidget;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

/**
 * Distinct, stable Intent identity for every widget affordance.
 *
 * Android PendingIntent identity ignores extras. In older versions, a new
 * checklist action and a selected note's edit shortcut could reuse one token
 * when their request codes collided. Unique action/data URI eliminates that.
 */
final class WidgetNavigation {
    static final String ACTION_OPEN_NOTE = "com.frostaz6.keptwidget.OPEN_NOTE";
    static final String ACTION_NEW_NOTE = "com.frostaz6.keptwidget.CREATE_TEXT";
    static final String ACTION_NEW_LIST = "com.frostaz6.keptwidget.CREATE_LIST";
    static final String ACTION_WIDGET_ROW = "com.frostaz6.keptwidget.WIDGET_ROW";
    private WidgetNavigation() {}

    static Intent newNote(Context c, int widgetId, String source, boolean list) {
        return new Intent(c, NoteEditorActivity.class)
            .setAction(list ? ACTION_NEW_LIST : ACTION_NEW_NOTE)
            .setData(Uri.parse("keptwidget://compose/" + source + "/" + widgetId + (list?"/list":"/text")))
            .putExtra(NoteEditorActivity.EXTRA_LIST,list);
    }

    static Intent openNote(Context c, long noteId, int widgetId, String source) {
        if (noteId <= 0) throw new IllegalArgumentException("Existing note ID required");
        return new Intent(c,NoteEditorActivity.class)
            .setAction(ACTION_OPEN_NOTE)
            .setData(Uri.parse("keptwidget://open/" + noteId + "/" + widgetId + "/" + source))
            .putExtra(NoteEditorActivity.EXTRA_ID,noteId);
    }

    /** A collection template intentionally has no data URI: fill-in supplies it. */
    static Intent rowTemplate(Context c,int widgetId,String type) {
        return new Intent(c,WidgetRouterActivity.class)
            .setAction(ACTION_WIDGET_ROW + "." + type + "." + widgetId)
            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,widgetId);
    }

    static Intent rowFillIn(long noteId, String rowAction, long itemId) {
        Intent fill=new Intent()
            .putExtra(NoteEditorActivity.EXTRA_ID,noteId)
            .putExtra(WidgetActionReceiver.EXTRA_ACTION,rowAction);
        String uri="keptwidget://note/" + noteId;
        if("toggle".equals(rowAction)) {
            fill.putExtra(WidgetActionReceiver.EXTRA_ITEM,itemId);
            uri+="/item/"+itemId;
        }
        return fill.setData(Uri.parse(uri));
    }

    static long noteId(Intent intent) {
        if(intent == null)return -1L;
        Uri data=intent.getData();
        if(data!=null && "keptwidget".equals(data.getScheme()) &&
            ("note".equals(data.getHost()) || "open".equals(data.getHost())) &&
            !data.getPathSegments().isEmpty()) {
            try{
                long id=Long.parseLong(data.getPathSegments().get(0));
                return id>0?id:-1;
            }catch(NumberFormatException ignored){return -1L;}
        }
        return intent.getLongExtra(NoteEditorActivity.EXTRA_ID,-1);
    }

    static long itemId(Intent intent) {
        if(intent==null)return -1L;
        Uri data=intent.getData();
        if(data!=null && "keptwidget".equals(data.getScheme()) &&
            "note".equals(data.getHost()) && data.getPathSegments().size()>=3 &&
            "item".equals(data.getPathSegments().get(1))) {
            try {
                long id=Long.parseLong(data.getPathSegments().get(2));
                return id>0?id:-1;
            }catch(NumberFormatException ignored){return -1L;}
        }
        return intent.getLongExtra(WidgetActionReceiver.EXTRA_ITEM,-1);
    }
}
