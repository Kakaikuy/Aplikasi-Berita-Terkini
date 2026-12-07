package com.capstone.kabarkini.core.data.source.remote.security

import okhttp3.CertificatePinner

object CertificatePins {

    private const val HOSTNAME = "newsapi.org"

    private val pinHashes = arrayOf(
        "sha256/OnNoXceVPSI2qAetLRjVU0g58nmGCMp1Wf6udwPiyck=",
        "sha256/kIdp6NNEd8wsugYyyIYFsi1ylMCED3hZbSR8ZFsa/A4=",
        "sha256/mEflZT5enoR1FuXLgYYGqnVEoZvmf9c2bVBpiOjYQ0c="
    )

    val pinner: CertificatePinner = CertificatePinner.Builder()
        .add(HOSTNAME, *pinHashes)
        .build()
}
