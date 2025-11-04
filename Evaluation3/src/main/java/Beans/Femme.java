package Beans;


import java.io.Serializable;
import java.util.*;

import javax.persistence.*;
@Entity
@NamedNativeQuery(
    name = "Femme.nombreEnfantsEntreDates",
    query = "SELECT SUM(m.nbr_enfant) " +
            "FROM mariage m " +
            "WHERE m.femme_id = :femmeId " +
            "AND m.date_debut >= :dateDebut " +
            "AND m.date_fin <= :dateFin",
    resultClass = Long.class 
)
@NamedQuery(
    name = "Femme.marieDeuxFoisOuPlus",
    query = "SELECT f FROM Femme f JOIN f.mariages m GROUP BY f HAVING COUNT(m) >= 2"
)
@PrimaryKeyJoinColumn(name = "femme_id")
public class Femme extends Personne {
    
    // Relation One-to-Many vers Mariage (épouse)
    @OneToMany(mappedBy = "femme", fetch = FetchType.LAZY)
    private List<Mariage> mariages;

	public List<Mariage> getMariages() {
		return mariages;
	}

	public void setMariages(List<Mariage> mariages) {
		this.mariages = mariages;
	}

	public Femme(List<Mariage> mariages) {
		super();
		this.mariages = mariages;
	}

	public Femme(String string, String string2, Date date) {

	}
    
	

}