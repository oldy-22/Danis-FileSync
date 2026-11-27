/* 
 * owned by dani - 1.0 - 01.01.25 aus FileSearcher:
 */
package filesync;

import java.io.*;
import java.util.Date;
import java.text.DateFormat;

import GUI.DE_FileSync;

/** hier wird die eigentliche Arbeit gemacht, Verzeichnisabgleiche vom Server dest herunter auf den Client source
 *  dies, damit man einen ordentlichen Baum vorfindet, in dem man seine neuen Dateien besser einordnen kann
 * @author heida
 */
public class MakeMasterTree {

	int found;
	File srcFolder, destFolder;
	
	DE_FileSync p;
	DateFormat tf = DateFormat.getTimeInstance(DateFormat.MEDIUM);

	/**
	 * 
	 * @param parent
	 * @param sourceFolder
	 * @param destinationFolder
	 */
	public MakeMasterTree(DE_FileSync parent, String sourceFolder, String destinationFolder) {
		this.found = 0;
		this.srcFolder = new File(sourceFolder);
		this.destFolder = new File(destinationFolder);
		this.p = parent;
	}

	public int synchronize(){
		if (! srcFolder.exists()) return found;

		String destFiles[] = destFolder.list();
		if (destFiles == null) return found;
		for(int i=0; i < destFiles.length; i++) {
			if (p.threadSearch == null) { return found; } // abort if thread was interrupted

			String fullFileName = destFiles[i];
			if ( fullFileName.contains("AppleDouble") ) continue; // für mein NAS WD Livebook, das macht immer so Daitene und Verz.

			String destFilename = destFolder.getAbsolutePath() + File.separator + fullFileName;
			String srcFilename = srcFolder.getAbsolutePath() + File.separator + fullFileName;

			File subDestFile = new File(destFilename);
			File subSrcFile = new File(srcFilename);
				
			if (subDestFile.isDirectory()) { // Verz.-abgleich
				if (!subSrcFile.exists()) {
					showStatus("Prüfe Ziel-Verzeichnis: " + destFilename);
					logLineBegin(srcFilename + "-> Verz. in Quelle zu erstellen: ");
					found++;
					// mit Testen geht das natürlich nicht, da er dann die Unterverzeichnisse zum sync in der Quelle nicht findet.
					// Daher erstmal nicht möglich für testen!
					logLineAppend(" erstelle Verzeichnis... ");
					subSrcFile.mkdirs();
					if (subSrcFile.canRead())
						logLineAppend("OK!");
					else
						writeError("NIO!!!");
				}
				// recursively mmt call for searching sub-folders:
				MakeMasterTree mmt = new MakeMasterTree(p, subSrcFile.getAbsolutePath(), subDestFile.getAbsolutePath());
				int foundInSub = mmt.synchronize();
				found += foundInSub;

				showStatus("Prüfe Ziel-Verzeichnis: " + destFilename);
			}
		}
		return found;
	}
	

	private void logLineBegin (String message) {
		p.writeLog("\n" + tf.format(new Date(System.currentTimeMillis())) +"-> "+ message);
	}
	
	private void logLineAppend (String message) {
		p.writeLog(message);
	}

	private void writeError (String message) {
		p.writeError(message);
	}

	private void showStatus (String message) {
		p.showStatus (message);
	}

}
