package com.frostaz6.keptwidget;

import static org.junit.Assert.*;
import android.content.Context;
import android.content.Intent;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

/** Regression for Android PendingIntent collisions between create and open. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk=33)
public class WidgetNavigationTest {
    private final Context ctx=RuntimeEnvironment.getApplication();

    @Test public void existingListAndNewListHaveDifferentIntentIdentity() {
        Intent open=WidgetNavigation.openNote(ctx,42L,8,"single-title");
        Intent newList=WidgetNavigation.newNote(ctx,8,"collection",true);
        assertFalse("Intent extras alone do NOT distinguish PendingIntents",
            open.filterEquals(newList));
        assertEquals(42L,WidgetNavigation.noteId(open));
        assertEquals(-1L,WidgetNavigation.noteId(newList));
    }

    @Test public void differentWidgetsAndProvidersCannotShareCreatePendingIntent() {
        Intent one=WidgetNavigation.newNote(ctx,7,"collection",true);
        Intent two=WidgetNavigation.newNote(ctx,7,"grid",true);
        Intent three=WidgetNavigation.newNote(ctx,8,"collection",true);
        Intent four=WidgetNavigation.newNote(ctx,7,"collection",false);
        assertFalse(one.filterEquals(two));
        assertFalse(one.filterEquals(three));
        assertFalse(one.filterEquals(four));
    }

    @Test public void selectedNoteIsEncodedInTheRowUriEvenWithoutExtras() {
        Intent template=WidgetNavigation.rowTemplate(ctx,12,"collection");
        Intent fill=WidgetNavigation.rowFillIn(1234L,"open",-1);
        Intent launched=new Intent(template);
        launched.fillIn(fill,0);
        launched.removeExtra(NoteEditorActivity.EXTRA_ID);
        assertEquals(1234L,WidgetNavigation.noteId(launched));
        assertEquals("open",launched.getStringExtra(WidgetActionReceiver.EXTRA_ACTION));
    }

    @Test public void checklistItemToggleCanRecoverIdsFromUri() {
        Intent template=WidgetNavigation.rowTemplate(ctx,19,"single");
        Intent launched=new Intent(template);
        launched.fillIn(WidgetNavigation.rowFillIn(56L,"toggle",98L),0);
        launched.removeExtra(NoteEditorActivity.EXTRA_ID);
        launched.removeExtra(WidgetActionReceiver.EXTRA_ITEM);
        assertEquals(56L,WidgetNavigation.noteId(launched));
        assertEquals(98L,WidgetNavigation.itemId(launched));
    }

    @Test public void collectionAndGridTemplatesHaveDistinctIdentity() {
        Intent a=WidgetNavigation.rowTemplate(ctx,4,"collection");
        Intent b=WidgetNavigation.rowTemplate(ctx,4,"grid");
        Intent c=WidgetNavigation.rowTemplate(ctx,5,"collection");
        assertFalse(a.filterEquals(b));
        assertFalse(a.filterEquals(c));
    }

    @Test(expected=IllegalArgumentException.class)
    public void anExistingNoteRouteCannotCreateANewNote() {
        WidgetNavigation.openNote(ctx,-1,42,"single-title");
    }
}
