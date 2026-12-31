package com.playerbox.app.admin

import java.security.MessageDigest

/** SHA-256 do e-mail do administrador, para não publicar o endereço no repositório. */
private const val ADMIN_EMAIL_HASH = "d845ff5d33003d8c9cbff015d6ba5e2f2341985f298eb3cbfe3874c30036bc5f"

/**
 * Decide só se o botão do painel aparece. A proteção real dos dados
 * está nas regras do Firestore.
 */
fun isAdmin(email: String): Boolean {
    val digest = MessageDigest.getInstance("SHA-256").digest(email.trim().lowercase().toByteArray())
    return digest.joinToString("") { "%02x".format(it) } == ADMIN_EMAIL_HASH
}
