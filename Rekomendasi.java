public class Rekomendasi {

    // Class pembantu untuk menyimpan MK yang belum bisa diambil beserta alasannya
    public static class MKGagal {
        private final String kode;
        private final String nama;
        private final String alasan;

        public MKGagal(String kode, String nama, String alasan) {
            this.kode = kode;
            this.nama = nama;
            this.alasan = alasan;
        }

        public String getKode() {
            return kode;
        }

        public String getNama() {
            return nama;
        }

        public String getAlasan() {
            return alasan;
        }
    }

    // Class pembantu untuk membungkus 2 daftar hasil evaluasi ke Main.java
    public static class HasilRekomendasi {
        private final SingleLinkedList bisaDiambil;     // berisi objek MataKuliah
        private final SingleLinkedList belumBisaDiambil; // berisi objek MKGagal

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
        SingleLinkedList belumBisaDiambil = new SingleLinkedList();

        if (mhs == null || hashTable == null) {
            return new HasilRekomendasi(bisaDiambil, belumBisaDiambil);
        }

        SingleLinkedList mkLulus = mhs.getMkLulus();
        String semesterBerikutnya = mhs.getSemesterBerikutnya(); // "Ganjil" atau "Genap"
        MataKuliah[] semuaMK = hashTable.getAll();

        if (semuaMK == null) {
            return new HasilRekomendasi(bisaDiambil, belumBisaDiambil);
        }

        for (int i = 0; i < semuaMK.length; i++) {
            MataKuliah mk = semuaMK[i];
            if (mk == null) {
                continue;
            }

            String kodeMK = mk.getKode().trim();

            // 1. Jika sudah lulus, lewati
            if (mkLulus != null && mkLulus.contains(kodeMK)) {
                continue;
            }

            // 2. Cek apakah ditawarkan pada semester berikutnya ("nomor;Ganjil" / "nomor;Genap")
            if (!ditawarkanPadaSemester(mk.getSemester(), semesterBerikutnya)) {
                continue;
            }

            // 3. Kasus khusus: SKR (Skripsi) hanya bisa diambil jika semua MK wajib sudah lulus
            if (kodeMK.equalsIgnoreCase("SKR")) {
                String wajibBelumLulus = cekSemuaMKWajibLulus(semuaMK, mkLulus, kodeMK);
                if (wajibBelumLulus.isEmpty()) {
                    bisaDiambil.add(mk);
                } else {
                    belumBisaDiambil.add(new MKGagal(
                        kodeMK,
                        mk.getNama(),
                        "belum menyelesaikan semua MK wajib (kurang: " + wajibBelumLulus + ")"
                    ));
                }
                continue;
            }

            // 4. Cek prasyarat menggunakan SingleLinkedList via getHead() dan mkLulus.contains(...)
            String prasyaratBelumLulus = cekPrasyaratBelumLulus(mk.getPrasyarat(), mkLulus);
            if (prasyaratBelumLulus.isEmpty()) {
                bisaDiambil.add(mk);
            } else {
                belumBisaDiambil.add(new MKGagal(
                    kodeMK,
                    mk.getNama(),
                    "belum lulus " + prasyaratBelumLulus
                ));
            }
        }

        return new HasilRekomendasi(bisaDiambil, belumBisaDiambil);
    }

    // Mengecek bagian "Ganjil" atau "Genap" dari format "nomor;Ganjil" atau "nomor;Genap"
    private boolean ditawarkanPadaSemester(String semesterRaw, String targetSemester) {
        if (semesterRaw == null || targetSemester == null) {
            return false;
        }
        String[] bagian = semesterRaw.split(";");
        if (bagian.length < 2) {
            return false;
        }
        String jenisSemesterMK = bagian[1].trim();
        return jenisSemesterMK.equalsIgnoreCase(targetSemester.trim());
    }

    // Mengecek seluruh MK wajib lain selain SKR
    private String cekSemuaMKWajibLulus(MataKuliah[] semuaMK, SingleLinkedList mkLulus, String kodeSKR) {
        StringBuilder kurang = new StringBuilder();

        for (int i = 0; i < semuaMK.length; i++) {
            MataKuliah other = semuaMK[i];
            if (other == null) {
                continue;
            }
            String kodeOther = other.getKode().trim();
            if (kodeOther.equalsIgnoreCase(kodeSKR)) {
                continue;
            }

            boolean sudahLulus = (mkLulus != null) && mkLulus.contains(kodeOther);
            if (!sudahLulus) {
                if (kurang.length() > 0) {
                    kurang.append(", ");
                }
                kurang.append(kodeOther);
            }
        }

        return kurang.toString();
    }

    // Iterasi prasyarat dari getHead() dan cek dengan mkLulus.contains(...)
    private String cekPrasyaratBelumLulus(SingleLinkedList prasyaratList, SingleLinkedList mkLulus) {
        if (prasyaratList == null || prasyaratList.getHead() == null) {
            return "";
        }

        StringBuilder belumLulus = new StringBuilder();
        // Sesuaikan tipe Node bila nama class node di SingleLinkedList berbeda (misal Node / LinkedListNode)
        var curr = prasyaratList.getHead();

        while (curr != null) {
            String kodePrasyarat = (curr.data != null) ? curr.data.toString().trim() : "";
            if (!kodePrasyarat.isEmpty()) {
                boolean sudahLulus = (mkLulus != null) && mkLulus.contains(kodePrasyarat);
                if (!sudahLulus) {
                    if (belumLulus.length() > 0) {
                        belumLulus.append(", ");
                    }
                    belumLulus.append(kodePrasyarat);
                }
            }
            curr = curr.next;
        }

        return belumLulus.toString();
    }
}