package jSyncManager.Protocol.Util.StdApps;

public class CategoryInfo {
	private String categoryName;
	private byte categoryID;
	private boolean modifiedFlag;
	public static final byte MAX_CATEGORIES = 16;
	public static final byte MAX_NAME_LENGTH = 16;
public CategoryInfo() {
	modifiedFlag = false;
	categoryName = "";
	categoryID = 0;
}
public byte getCategoryID() {
	return categoryID;
}
public String getCategoryName() {
	return categoryName;
}
public boolean getModifiedFlag() {
	return modifiedFlag;
}
public void setCategoryID(byte byte0) {
	categoryID = byte0;
}
public void setCategoryName(String s) {
	categoryName = s;
}
void setModifiedFlag(boolean flag) {
	modifiedFlag = flag;
}
}
