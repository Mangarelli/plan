package uy.plan.cuentas.dto;

import uy.plan.cuentas.modelo.PerfilOrganizador;

/** Perfil del organizador tal como lo ve y lo edita su dueño, con el WhatsApp en formato local. */
public record PerfilOrganizadorDto(String nombrePublico, String descripcion, String fotoUrl, String whatsapp) {

	public PerfilOrganizadorDto(PerfilOrganizador perfil) {
		this(perfil.getNombrePublico(), perfil.getDescripcion(), perfil.getFotoUrl(), perfil.getWhatsappLocal());
	}
}
