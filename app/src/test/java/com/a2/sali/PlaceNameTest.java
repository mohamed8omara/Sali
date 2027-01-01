package com.a2.sali;

import android.content.Context;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.*;
import static org.junit.Assert.*;

/** 2.3.2: wherever the app names the place it must be a name, never a pair of numbers. He asked for the
 *  city, «طنطا», not «30.79, 31.00». */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "w411dp-h891dp-xxhdpi")
public class PlaceNameTest {
  static Context app() {
    Context c = RuntimeEnvironment.getApplication();
    c.getSharedPreferences("sali", 0).edit().clear().commit();
    return c;
  }

  @Test public void aKnownPointBecomesTheCityName() {
    Context c = app();
    Prefs.put(c, "lang", "ar");
    assertEquals("طنطا", Engine.placeName(c, 30.7865, 31.0004));
    assertEquals("القاهرة", Engine.placeName(c, 30.0444, 31.2357));
  }

  @Test public void theNameFollowsTheAppLanguage() {
    Context c = app();
    Prefs.put(c, "lang", "en");
    assertEquals("Tanta", Engine.placeName(c, 30.7865, 31.0004));
  }

  @Test public void aPointFarFromEveryCityIsStillNotANumber() {
    Context c = app();
    Prefs.put(c, "lang", "ar");
    String name = Engine.placeName(c, 0.0, -140.0); // open ocean
    assertEquals("موقعك الحالي", name);
    Prefs.put(c, "lang", "en");
    assertEquals("Current location", Engine.placeName(c, 0.0, -140.0));
  }

  @Test public void noPlaceNameCarriesADigit() {
    Context c = app();
    for (String lang : new String[]{"ar", "en"}) {
      Prefs.put(c, "lang", lang);
      for (double[] p : new double[][]{{30.7865, 31.0004}, {30.0444, 31.2357}, {0, -140}, {51.5072, -0.1276}}) {
        String name = Engine.placeName(c, p[0], p[1]);
        for (char ch : name.toCharArray())
          assertFalse(name, (ch >= '0' && ch <= '9') || (ch >= '\u0660' && ch <= '\u0669'));
      }
    }
  }

  @Test public void aCoordinatePairStoredAsTheCityIsHealedOnce() {
    Context c = app();
    Prefs.put(c, "lang", "ar");
    Prefs.put(c, "lat", 30.7865);
    Prefs.put(c, "lng", 31.0004);
    Prefs.put(c, "city", "30.79, 31.00"); // what the old manual-coordinates dialog used to save
    assertEquals("طنطا", Engine.city(c));
    // and it is written back, so nothing has to heal it twice
    assertEquals("طنطا", Prefs.s(c, "city", ""));
  }

  @Test public void aRealNameIsLeftAlone() {
    Context c = app();
    Prefs.put(c, "lang", "ar");
    Prefs.put(c, "city", "طنطا");
    assertEquals("طنطا", Engine.city(c));
    assertFalse(Engine.numbered("طنطا"));
    assertTrue(Engine.numbered("30.79, 31.00"));
    assertFalse(Engine.numbered(""));
  }
}
