package Proyek2;


public class Rekomendasi {

    public static class HasilRekomendasi {
        private final SingleLinkedList bisaDiambil;      
        private final SingleLinkedList belumBisaDiambil; 

        public HasilRekomendasi(SingleLinkedList bisaDiambil, SingleLinkedList belumBisaDiambil) {
            this.bisaDiambil = bisaDiambil;
            this.belumBisaDiambil = belumBisaDiambil;
        }

        public SingleLinkedList getBisaDiambil() {
            return bisaDiambil;
        }

        public SingleLinkedList getBelumBisaDiambil() {
            return belumBisaDiambil;
        }
    }

    public HasilRekomendasi evaluasi(Mahasiswa mhs, HashTableMataKuliah hashTable) {
        SingleLinkedList bisaDiambil = new SingleLinkedList();
        bisaDiambil.init();
        SingleLinkedList belumBisaDiambil = new SingleLinkedList();
        belumBisaDiambil.init();

        if (mhs == null || hashTable == null) {
            return new HasilRekomendasi(bisaDiambil, belumBisaDiambil);
        }

        SingleLinkedList mkLulus = mhs.getMkLulus();
        String semesterBerikutnya = mhs.getSemesterBerikutnya(); 
        MataKuliah[] semuaMK = hashTable.getAll();

        for (int i = 0; i < semuaMK.length; i++) {
            MataKuliah mk = semuaMK[i];
            if (mk == null) continue;

            String kodeMK = mk.getKode().trim();

            // 1. Sudah lulus, tidak perlu direkomendasikan lagi
            if (sudahLulus(mkLulus, kodeMK)) continue;

            // 2. Harus ditawarkan pada semester berikutnya
            if (!ditawarkanPadaSemester(mk.getSemester(), semesterBerikutnya)) continue;

            // 3. Kasus khusus SKR: semua MK wajib lain harus sudah lulus
            if (kodeMK.equalsIgnoreCase("SKR")) {
                int jumlahKurang = hitungMKWajibBelumLulus(semuaMK, mkLulus, kodeMK);
                if (jumlahKurang == 0) {
                    bisaDiambil.add(kodeMK);
                } else {
                    belumBisaDiambil.add(kodeMK + ": belum lulus semua MK wajib (kurang "
                            + jumlahKurang + " MK)");
                }
                continue;
            }

            // 4. Cek prasyarat dengan penelusuran balik
            String prasyaratBelumLulus = cariPrasyaratBelumLulus(kodeMK, semuaMK, mkLulus);
            if (prasyaratBelumLulus.isEmpty()) {
                bisaDiambil.add(kodeMK);
            } else {
                belumBisaDiambil.add(kodeMK + ": belum lulus " + prasyaratBelumLulus);
            }
        }

        return new HasilRekomendasi(bisaDiambil, belumBisaDiambil);
    }

    // Format semester internal: "nomor;Ganjil", "nomor;Genap", atau "nomor;Keduanya"
    private boolean ditawarkanPadaSemester(String semesterRaw, String targetSemester) {
        if (semesterRaw == null || targetSemester == null) return false;

        String[] bagian = semesterRaw.split(";");
        if (bagian.length < 2) return false;

        String jenis = bagian[1].trim();
        if (jenis.equalsIgnoreCase("Keduanya")) return true; 
        return jenis.equalsIgnoreCase(targetSemester.trim());
    }

    private String cariPrasyaratBelumLulus(String kodeTarget, MataKuliah[] semuaMK,
                                           SingleLinkedList mkLulus) {
        StringBuilder belumLulus = new StringBuilder();

        for (int i = 0; i < semuaMK.length; i++) {
            MataKuliah calon = semuaMK[i];
            if (calon == null) continue;

            SingleLinkedList mkLanjutan = calon.getPrasyarat();
            if (mkLanjutan == null || mkLanjutan.getHead() == null) continue;

            if (mkLanjutan.contains(kodeTarget)) {
                String kodePrasyarat = calon.getKode().trim();
                if (!sudahLulus(mkLulus, kodePrasyarat)) {
                    if (belumLulus.length() > 0) belumLulus.append(", ");
                    belumLulus.append(kodePrasyarat);
                }
            }
        }
        return belumLulus.toString();
    }

    // Menghitung MK wajib (selain SKR) yang belum lulus
    private int hitungMKWajibBelumLulus(MataKuliah[] semuaMK, SingleLinkedList mkLulus,
                                        String kodeSKR) {
        int jumlah = 0;
        for (int i = 0; i < semuaMK.length; i++) {
            MataKuliah mk = semuaMK[i];
            if (mk == null) continue;
            String kode = mk.getKode().trim();
            if (kode.equalsIgnoreCase(kodeSKR)) continue;
            if (!sudahLulus(mkLulus, kode)) jumlah++;
        }
        return jumlah;
    }

    private boolean sudahLulus(SingleLinkedList mkLulus, String kode) {
        return mkLulus != null && mkLulus.contains(kode);
    }
}
