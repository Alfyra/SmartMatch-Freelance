# SmartMatch - Smart Freelance and Project Matching System (D21)

Java 17+ (diuji di Java 21). Aplikasi desktop berbasis konsol.

## Kompilasi dan jalankan
    javac -d out $(find src -name "*.java")
    java -cp out com.smartmatch.Main                 # aplikasi
    java -cp out com.smartmatch.test.TestRunner      # 12 skenario pengujian

Tips: pilih menu 11 (Isi Data Contoh), lalu menu 5 dengan id proyek P005.
Data tersimpan di data/smartmatch.dat (Java Serialization).
