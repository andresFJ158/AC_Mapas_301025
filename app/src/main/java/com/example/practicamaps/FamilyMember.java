package com.example.practicamaps;

// Modelo que representa a un familiar con relación, ubicación y contexto.
public class FamilyMember {
	// Categorías de relación familiar.
	public enum Relationship {
		SELF,
		PARENT,
		GRANDPARENT,
		UNCLE_AUNT,
		SIBLING,
		COUSIN
	}

	private final String fullName;
	private final Relationship relationship;
	private final double latitude;
	private final double longitude;
	private final String placeDescription;
	private final String years;

	// Crea un familiar con su relación, coordenadas, lugar y periodo.
	public FamilyMember(String fullName,
			Relationship relationship,
			double latitude,
			double longitude,
			String placeDescription,
			String years) {
		this.fullName = fullName;
		this.relationship = relationship;
		this.latitude = latitude;
		this.longitude = longitude;
		this.placeDescription = placeDescription;
		this.years = years;
	}

	// Nombre completo mostrado en el marcador.
	public String getFullName() {
		return fullName;
	}

	// Relación con la persona.
	public Relationship getRelationship() {
		return relationship;
	}

	// Latitud de la ubicación.
	public double getLatitude() {
		return latitude;
	}

	// Longitud de la ubicación.
	public double getLongitude() {
		return longitude;
	}

	// Descripción breve del lugar.
	public String getPlaceDescription() {
		return placeDescription;
	}

	// Periodo asociado a la residencia.
	public String getYears() {
		return years;
	}
}


