package Proyek2;

public class Main {

    private static final String fileMataKuliah = "matakuliah.csv";
    private static final String filePrasyarat  = "prasyarat.csv";
    private static final int kapasitasHash     = 31; 

    public static void main(String[] args) {
        // 1. Kita muat data mata kuliah dan prasyarat ke hash table
        HashTableMataKuliah hashTable = new HashTableMataKuliah(kapasitasHash);
        FileReaders.loadMataKuliah(fileMataKuliah, hashTable);
        FileReaders.loadPrasyarat(filePrasyarat, hashTable);

        // 2. Tentukan file mahasiswa yang diproses
        String[] daftarFileMhs;
        if (args.length > 0) {
            daftarFileMhs = args;
        } else {
            daftarFileMhs = new String[] {"mhs_01.txt", "mhs_02.txt", "mhs_03.txt"};
        }

        // 3. Evaluasi dan tampilkan hasil setiap mahasiswa
        Rekomendasi rekomendasi = new Rekomendasi();
        for (int i = 0; i < daftarFileMhs.length; i++) {
            Mahasiswa mhs = FileReaders.loadMahasiswa(daftarFileMhs[i]);
            if (mhs == null) {
                System.out.println("File " + daftarFileMhs[i] + " gagal dibaca, dilewati.\n");
                continue;
            }

            Rekomendasi.HasilRekomendasi hasil = rekomendasi.evaluasi(mhs, hashTable);
            tampilkanHasil(daftarFileMhs[i], mhs, hasil, hashTable);
        }
    }

    private static void tampilkanHasil(String namaFile, Mahasiswa mhs,
                                       Rekomendasi.HasilRekomendasi hasil,
                                       HashTableMataKuliah hashTable) {
        System.out.println("");
        System.out.println("File: " + namaFile + "  |  Semester berikutnya: "
                + mhs.getSemesterBerikutnya());
        System.out.println("------------------------------------------------");

        // Daftar MK yang bisa diambil 
        System.out.println("Daftar MK yang bisa diambil:");
        Node curr = hasil.getBisaDiambil().getHead();
        int nomor = 1;
        int totalSks = 0;
        if (curr == null) {
            System.out.println("   (tidak ada)");
        }
        while (curr != null) {
            MataKuliah mk = hashTable.get(curr.data);
            if (mk != null) {
                System.out.printf("%2d. %-5s %-42s %s SKS%n",
                        nomor, mk.getKode(), mk.getNama(), mk.getSks());
                totalSks += parseSks(mk.getSks());
                nomor++;
            }
            curr = curr.next;
        }
        if (nomor > 1) {
            System.out.println("    Total: " + totalSks + " SKS");
        }

        // Daftar MK yang belum bisa diambil beserta alasan
        System.out.println();
        System.out.println("Daftar MK yang belum bisa diambil semester depan:");
        curr = hasil.getBelumBisaDiambil().getHead();
        if (curr == null) {
            System.out.println("   (tidak ada)");
        }
        while (curr != null) {
            System.out.println(curr.data);
            curr = curr.next;
        }
        System.out.println();
    }

    private static int parseSks(String sks) {
        try {
            return Integer.parseInt(sks.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
