package com.example.dravenchenmodulesix;

/**
 * Turns a raw lux reading into a plain-language description.
 * Kept separate from MainActivity so it can be unit tested without a device.
 */
public final class LightLevel {

    private LightLevel() {
        // Utility class
    }

    /**
     * @param lux ambient light level reported by the light sensor
     * @return a short label for that brightness range
     */
    public static String describe(float lux) {
        if (lux < 10f) {
            return "Dark";
        } else if (lux < 200f) {
            return "Dim indoor light";
        } else if (lux < 1000f) {
            return "Bright indoor light";
        } else if (lux < 10000f) {
            return "Overcast daylight";
        } else {
            return "Direct sunlight";
        }
    }
}
