package jSyncManager.Tools;

/**
 * A class to provide string manipulation routines.
 * This class only provides static methods, and thus cannot be initialized.
 * @author Brad BARCLAY &lt;bbarclay@acm.org&gt;
 * @version 1.0
 */

public class StringManipulator {
/**
 * This method was created in VisualAge.
 */

private StringManipulator() {
}
/**
 * This method returns the substring from the first character 
 * to the first null, if one exists.
 * @return the substring of the given string up to the first null.
 * @param s the string to strip.
 */

public static String strip(String s) {
	if(s.indexOf(0)==-1) {
		return s;
	} else {
		return s.substring(0, s.indexOf(0));
	}
}
}
