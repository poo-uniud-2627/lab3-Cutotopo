// Ultimate Tris — Programmazione Orientata agli Oggetti e Laboratori, Udine, a.a. 2026-27
package tris;

import griglia.Griglia;   // vi servirà

/**
 * Una partita di Ultimate Tris: nove tris piccoli dentro un tris grande, 3 × 3.
 * Una casella si indica con quattro numeri da 0 a 2: rigaGrande e colonnaGrande dicono il tris
 * piccolo, riga e colonna la casella dentro il tris piccolo (dall'alto e da sinistra).
 *
 * Le regole:
 * 1. Comincia X; poi si gioca a turno. Si gioca in una casella vuota.
 * 2. La casella in cui si gioca manda l'altro nel tris piccolo nella stessa posizione: chi gioca
 *    nella casella (riga, colonna) di un tris piccolo manda l'avversario nel tris piccolo
 *    (riga, colonna) del tris grande. Alla prima mossa si gioca dove si vuole.
 * 3. Un tris piccolo lo vince chi ci fa tris per primo; da quel momento lì non si gioca più.
 *    Un tris piccolo pieno senza tris non lo vince nessuno.
 * 4. Se il tris piccolo dove si è mandati è già vinto o pieno, si gioca in qualunque tris piccolo
 *    non vinto e non pieno.
 * 5. Vince la partita chi vince tre tris piccoli in fila (riga, colonna o diagonale del tris grande):
 *    lì la partita finisce, e non si gioca più.
 *    Se non resta nessuna mossa possibile e nessuno ha vinto, la partita finisce pari.
 */
public class UltimateTris {
    // scrivete qui i campi che vi servono: le caselle in una Griglia (un tris piccolo è una
    private Griglia<Griglia<Segno>> griglia;

    private Segno vincitore;
    private Segno turno;
    private boolean finita;
    private Griglia<Segno> trisAttivo;

    // Griglia<Segno>, il tris grande una Griglia<Griglia<Segno>>), di chi è il turno, dove si è mandati

    /** Una partita nuova: tutte le caselle vuote, tocca a X, si gioca dove si vuole. */
    public UltimateTris() {
        this.griglia = new Griglia<>(3, 3);
        for (int r = 0; r < this.griglia.getRighe(); r++) {
            for (int c = 0; c < this.griglia.getColonne(); c++) {
                this.griglia.metti(r, c, new Griglia<>(3, 3));
            }
        }

        this.vincitore = null;
        this.turno = Segno.X;
        this.finita = false;
        this.trisAttivo = null;
    }

    /** Chi deve giocare adesso: X o O. */
    public Segno getTurno() {
        return this.turno;
    }

    private boolean isDentro(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!this.griglia.isDentro(rigaGrande, colonnaGrande)) {
            return false;
        }

        Griglia<Segno> i = this.griglia.get(rigaGrande, colonnaGrande);

        if (i == null) {
            return false;
        }

        if (!i.isDentro(riga, colonna)) {
            return false;
        }

        return true;
    }

    /** Il segno nella casella, o null se è vuota. Se uno dei numeri non è fra 0 e 2 lancia IllegalArgumentException. */
    public Segno get(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!this.isDentro(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException("coordinate non valide");
        }

        return this.griglia.get(rigaGrande, colonnaGrande).get(riga, colonna);
    }

    /** Chi ha vinto il tris piccolo (rigaGrande, colonnaGrande), o null se non l'ha vinto nessuno. Se fuori, IllegalArgumentException. */
    public Segno getVincitore(int rigaGrande, int colonnaGrande) {
        if (!this.griglia.isDentro(rigaGrande, colonnaGrande)) {
            throw new IllegalArgumentException("rigaGrande/colonnaGrande devono essere inclusi nella griglia");
        }

        Griglia<Segno> i = this.griglia.get(rigaGrande, colonnaGrande);
        if (i == null) {
            return null;
        }

        return i.tris();
    }

    /** Chi ha vinto la partita, o null se non l'ha vinta nessuno (ancora, o perché è finita pari). */
    public Segno getVincitore() {
        return this.vincitore; // scrivete qui
    }

    /** Vero se la partita è finita: qualcuno l'ha vinta, o non resta nessuna mossa possibile. */
    public boolean isFinita() {
        return this.finita; // scrivete qui
    }

    /**
     * Vero se chi ha il turno può giocare in quella casella, secondo le regole: i numeri fra 0 e 2,
     * la partita non finita, la casella vuota, il tris piccolo non vinto, e quello dove si è mandati
     * (o uno qualunque non vinto e non pieno, se quello dove si è mandati è vinto o pieno).
     */
    public boolean isValida(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (this.finita) {
            return false;
        }
        if (!this.isDentro(rigaGrande, colonnaGrande, riga, colonna)) {
            return false;
        }

        Griglia<Segno> curr = this.griglia.get(rigaGrande, colonnaGrande);
        if (curr.tris() != null || curr.isPiena()) {
            return false;
        }
        if (curr.get(riga, colonna) != null) {
            return false;
        }

        if (this.trisAttivo != null) {
            return this.trisAttivo == curr;
        }

        return true;
    }

    private void aggiornaStato() {
        Griglia<Segno> vincitori = new Griglia<>(3, 3);
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                Segno vincitorePiccolo = this.griglia.get(r, c).tris();
                if (vincitorePiccolo != null) {
                    vincitori.metti(r, c, vincitorePiccolo);
                }
            }
        }

        this.vincitore = vincitori.tris();
        if (this.vincitore != null) {
            this.finita = true;
        } else if (this.partitaBloccata()) {
            this.finita = true;
        } else {
            this.finita = false;
        }
    }

    private boolean subTrisBloccato(int rigaGrande, int colonnaGrande) {
        Griglia<Segno> curr = this.griglia.get(rigaGrande, colonnaGrande);
        return curr.tris() != null || curr.isPiena();
    }

    private boolean partitaBloccata() {
        for (int i = 0; i < this.griglia.getRighe(); i++) {
            for (int j = 0; j < this.griglia.getColonne(); j++) {
                if (!this.subTrisBloccato(i, j)) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Mette il segno di chi ha il turno nella casella, e passa il turno all'altro.
     * Se la mossa non è valida (isValida è falso) lancia IllegalArgumentException, e la partita non cambia.
     */
    public void gioca(int rigaGrande, int colonnaGrande, int riga, int colonna) {
        if (!this.isValida(rigaGrande, colonnaGrande, riga, colonna)) {
            throw new IllegalArgumentException("mossa non valida");
        }

        this.griglia.get(rigaGrande, colonnaGrande).metti(riga, colonna, this.getTurno());
        
        if (this.turno == Segno.X) {
            this.turno = Segno.O;
        } else {
            this.turno = Segno.X;
        }

        this.aggiornaStato();

        if (!this.finita && !this.subTrisBloccato(riga, colonna)) {
            this.trisAttivo = this.griglia.get(riga, colonna);
        } else {
            this.trisAttivo = null;
        }
    }
}
