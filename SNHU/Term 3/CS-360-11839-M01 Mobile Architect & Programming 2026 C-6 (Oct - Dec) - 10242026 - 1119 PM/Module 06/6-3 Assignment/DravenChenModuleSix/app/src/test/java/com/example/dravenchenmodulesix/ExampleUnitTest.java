package com.example.dravenchenmodulesix;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Local unit tests for the lux-to-label mapping used by MainActivity.
 */
public class ExampleUnitTest {
    @Test
    public void describe_coversEachRange() {
        assertEquals("Dark", LightLevel.describe(0f));
        assertEquals("Dim indoor light", LightLevel.describe(50f));
        assertEquals("Bright indoor light", LightLevel.describe(500f));
        assertEquals("Overcast daylight", LightLevel.describe(5000f));
        assertEquals("Direct sunlight", LightLevel.describe(40000f));
    }

    @Test
    public void describe_boundariesBelongToTheBrighterRange() {
        assertEquals("Dim indoor light", LightLevel.describe(10f));
        assertEquals("Bright indoor light", LightLevel.describe(200f));
        assertEquals("Overcast daylight", LightLevel.describe(1000f));
        assertEquals("Direct sunlight", LightLevel.describe(10000f));
    }
}
