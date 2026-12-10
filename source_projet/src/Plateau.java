// Responsables : Christian Jin et Jacques Lin

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import static java.lang.String.valueOf;

public class Plateau extends JPanel {

    private Case[][] monPlateau;

    public Plateau() {
        this.monPlateau = new Case[6][5];
        this.setLayout(new GridLayout(6, 5, 2, 2));
        this.setBackground(Color.DARK_GRAY);

        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 5; j++) {
                this.monPlateau[i][j] = new Case(Color.GRAY, i, j, 0);
                this.monPlateau[i][j].setBorder(Yote.empty);
                this.add(this.monPlateau[i][j]);
            }
        }
    }

    public Case getCase(int i, int j) {
        if (i >= 0 && i < 6 && j >= 0 && j < 5) {
            return this.monPlateau[i][j];
        }
        return null;
    }

    public boolean isIn(Case c) {
        if (c == null) {
            return false;
        }
        
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 5; j++) {
                if (this.monPlateau[i][j] == c) {
                    return true;
                }
            }
        }
        return false;
    }
 
    public int coupValide(Case dep, Case arr) { //Teste si la Pion qui est en dep peut de deplacer en arr : renvoie 0 si deplacement interdit, 1 si deplacement valide, 2 si prise valide
        if (dep == null || arr == null || !dep.isOccupe()) {
            return 0;
        }
        
        if (dep.getTypeCase() == 1 && isIn(arr) && !arr.isOccupe()) {
            return 1;
        }
        
        if (verifieDeplacementHor(dep, arr) || verifieDeplacementVert(dep, arr)) {
            return 1;
        }
        
        if (verifieDeplacementHorPrise(dep, arr) || verifieDeplacementVertPrise(dep, arr)) {
            return 2;
        }
        return 0;
    }

    public boolean verifieDeplacementVertPrise(Case dep, Case arr) {
        if (!isIn(dep) || !isIn(arr) || !dep.isOccupe() || arr.isOccupe()) {
            return false;
        }
        
        if (dep.getOrdonnee() == arr.getOrdonnee() && Yote.abs(dep.getAbscisse() - arr.getAbscisse()) == dep.getPion().getMvtPrise()) {
            int milieuAbs = (dep.getAbscisse() + arr.getAbscisse()) / 2;
            Case milieu = this.monPlateau[milieuAbs][dep.getOrdonnee()];
            return milieu.isOccupe() && milieu.getPion().getCouleur() != dep.getPion().getCouleur();
        }
        return false;
    }

    public boolean verifieDeplacementHorPrise(Case dep, Case arr) {
        if (!isIn(dep) || !isIn(arr) || !dep.isOccupe() || arr.isOccupe()) {
            return false;
        }
        
        if (dep.getAbscisse() == arr.getAbscisse() && Yote.abs(dep.getOrdonnee() - arr.getOrdonnee()) == dep.getPion().getMvtPrise()) {
            int milieuOrd = (dep.getOrdonnee() + arr.getOrdonnee()) / 2;
            Case milieu = this.monPlateau[dep.getAbscisse()][milieuOrd];
            return milieu.isOccupe() && milieu.getPion().getCouleur() != dep.getPion().getCouleur();
        }
        return false;
    }

    public boolean verifieDeplacementVert(Case dep, Case arr) {
        if (!isIn(dep) || !isIn(arr) || !dep.isOccupe() || arr.isOccupe()) {
            return false;
        }
        return dep.getOrdonnee() == arr.getOrdonnee() && Yote.abs(dep.getAbscisse() - arr.getAbscisse()) == dep.getPion().getMvt();
    }

    public boolean verifieDeplacementHor(Case dep, Case arr) {
        if (!isIn(dep) || !isIn(arr) || !dep.isOccupe() || arr.isOccupe()) {
            return false;
        }
        return dep.getAbscisse() == arr.getAbscisse() && Yote.abs(dep.getOrdonnee() - arr.getOrdonnee()) == dep.getPion().getMvt();
    }

    public Case casePrise(Case dep, Case arr) {
        if (verifieDeplacementHorPrise(dep, arr) || verifieDeplacementVertPrise(dep, arr)) {
            int milieuAbs = (dep.getAbscisse() + arr.getAbscisse()) / 2;
            int milieuOrd = (dep.getOrdonnee() + arr.getOrdonnee()) / 2;
            return this.monPlateau[milieuAbs][milieuOrd];
        }
        return null;
    }

    public void jouerCoupPrise(Case dep, Case arr) {
        if (coupValide(dep, arr) != 2) {
            return;
        }

        Case prise = casePrise(dep, arr);
        CouleurPion couleurAdverse = prise.getPion().getCouleur();
        Yote.casePrise = null;

        arr.setPion(dep.getPion());
        dep.setPion(null);
        dep.setBorder(Yote.empty);
        prise.setPion(null);

        if (couleurAdverse == CouleurPion.blanc) {
            Yote.nbPionBlanc--;
        } else {
            Yote.nbPionNoir--;
        }

        Yote.scoreBlanc.setText("Score Joueur Blanc \n " + valueOf(Yote.nbPionBlanc));
        Yote.scoreNoir.setText("Score Joueur Noir \n" + valueOf(Yote.nbPionNoir));

        if (Yote.nbPionBlanc == 0 || Yote.nbPionNoir == 0) {
            String[] lesTextes = {"Recommencer", "Fermer le jeu"};
            int retour = JOptionPane.showOptionDialog(this, "Partie terminée. Le joueur " + couleurAdverse + " a perdu !", "Fin de jeu", 1, 1, new ImageIcon(), lesTextes, lesTextes[0]);
            if (retour == 0) {
                this.reinitialiser();
            } else {
                Yote.fenetrePrincipale.dispose();
            }
            return;
        }

        Fenetre.boutonAnnuler.setEnabled(true);
        Yote.etat = 2;
        Yote.fenetrePrincipale.repaint();
        Yote.fenetrePrincipale.validate();
    }

    public void jouerCoup(Case dep, Case arr) {
        if (coupValide(dep, arr) != 1) {
            return;
        }

        arr.setPion(dep.getPion());
        dep.setPion(null);
        dep.setBorder(Yote.empty);

        Fenetre.boutonAnnuler.setEnabled(true);
        
        if (Yote.joueur == CouleurPion.blanc) {
            Yote.joueur = CouleurPion.noir;
        } else {
            Yote.joueur = CouleurPion.blanc;
        }
        
        Yote.etat = 0;

        Yote.fenetrePrincipale.repaint();
        Yote.fenetrePrincipale.validate();
    }

    public void annulerCoup(Case dep, Case arr) {
        if (dep == null || arr == null || !arr.isOccupe()) {
            return;
        }

        Pion pionDeplace = arr.getPion();
        CouleurPion couleurAttaquant = pionDeplace.getCouleur();
        CouleurPion couleurAdverse; 
        if (couleurAttaquant == CouleurPion.blanc) {
            couleurAdverse = CouleurPion.noir;
        } else {
            couleurAdverse = CouleurPion.blanc;
        }
        
        boolean etaitUnePrise = (dep.getTypeCase() == 0) && (Yote.abs(dep.getAbscisse() - arr.getAbscisse()) == 2 || Yote.abs(dep.getOrdonnee() - arr.getOrdonnee()) == 2);
        
        dep.setPion(pionDeplace);
        arr.setPion(null);
        dep.setBorder(Yote.empty);
        arr.setBorder(Yote.empty);

        if (etaitUnePrise) {
            int milieuAbs = (dep.getAbscisse() + arr.getAbscisse()) / 2;
            int milieuOrd = (dep.getOrdonnee() + arr.getOrdonnee()) / 2;
            this.monPlateau[milieuAbs][milieuOrd].setPion(new Pion(couleurAdverse));

            if (couleurAdverse == CouleurPion.blanc) {
                Yote.nbPionBlanc++;
            } else {
                Yote.nbPionNoir++;
            }

            if (Yote.etat == 0 && Yote.casePrise != null && !Yote.casePrise.isOccupe()) {
                Yote.casePrise.setPion(new Pion(couleurAdverse));
                if (couleurAdverse == CouleurPion.blanc) {
                    Yote.nbPionBlanc++;
                } else {
                    Yote.nbPionNoir++;
                }
                Yote.casePrise = null;
            }
            Yote.joueur = couleurAttaquant;
        } else {
            Yote.joueur = couleurAttaquant;
        }

        Yote.scoreBlanc.setText("Score Joueur Blanc \n " + valueOf(Yote.nbPionBlanc));
        Yote.scoreNoir.setText("Score Joueur Noir \n" + valueOf(Yote.nbPionNoir));

        Yote.etat = 0;
        Fenetre.boutonAnnuler.setEnabled(false);

        Yote.fenetrePrincipale.repaint();
        Yote.fenetrePrincipale.validate();
    }

    public void reinitialiser() {
        for (int i = 0; i < 6; i++) {
            for (int j = 0; j < 5; j++) {
                this.monPlateau[i][j].setPion(null);
                this.monPlateau[i][j].setBorder(Yote.empty);
            }
        }

        for (int i = 0; i < 12; i++) {
            Case couleurBlanc = (Case) Yote.stockBlanc.getComponent(i);
            couleurBlanc.setPion(new Pion(CouleurPion.blanc));
            couleurBlanc.setBorder(Yote.empty);

            Case couleurNoir = (Case) Yote.stockNoir.getComponent(i);
            couleurNoir.setPion(new Pion(CouleurPion.noir));
            couleurNoir.setBorder(Yote.empty);
        }

        Yote.nbPionBlanc = 12;
        Yote.nbPionNoir = 12;
        Yote.joueur = CouleurPion.blanc;
        Yote.etat = 0;

        Yote.caseDep = null;
        Yote.caseArr = null;
        Yote.casePrise = null;

        Yote.scoreBlanc.setText("Score Joueur Blanc \n " + valueOf(Yote.nbPionBlanc));
        Yote.scoreNoir.setText("Score Joueur Noir \n" + valueOf(Yote.nbPionNoir));

        Fenetre.boutonAnnuler.setEnabled(false);

        Yote.fenetrePrincipale.repaint();
        Yote.fenetrePrincipale.validate();
    }
}
