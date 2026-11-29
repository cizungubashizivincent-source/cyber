package com.phisher.facebook

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.phisher.facebook.databinding.ActivityMainBinding
import com.phisher.facebook.models.FakeAccount
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // ⚙️ CONFIGURATION Supabase (même base que le phisher)
    private val SUPABASE_URL = "https://hmjhdifnoaelciniccpx.supabase.co"
    private val SUPABASE_ANON_KEY = "sb_publishable_I-8XHBpWFlpBv-5QcpB4NA_GEZXOfgF"

    private lateinit var supabase: SupabaseClient
    private val logFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supabase = SupabaseClient(SUPABASE_URL, SUPABASE_ANON_KEY)

        // Charger les stats au démarrage
        loadStats()

        // Bouton : Générer 1000 profils
        binding.btnGenerate.setOnClickListener {
            generateAccounts()
        }

        // Bouton : Planifier les actions
        binding.btnPlan.setOnClickListener {
            planActions()
        }

        // Bouton : Exécuter maintenant
        binding.btnExecute.setOnClickListener {
            executeActions()
        }
    }

    // ── Générer 1000 profils ───────────────────────────────────

    private fun generateAccounts() {
        setBusy(true)
        appendLog("Génération de 1000 profils fictifs...")

        val count = 1000
        var totalInserted = 0
        var batchIndex = 0
        val totalBatches = (count + 99) / 100

        FakeAccountGenerator.generateInBatches(count) { batch, index, total ->
            batchIndex = index
            appendLog("Batch $index/$total : insertion de ${batch.size} profils...")

            supabase.insertAccounts(batch) { success, error ->
                runOnUiThread {
                    if (success) {
                        totalInserted += batch.size
                        appendLog("  ✅ Batch $index/$total OK (${batch.size} profils)")
                        if (index == total) {
                            appendLog("🎉 $totalInserted profils générés avec succès !")
                            loadStats()
                            setBusy(false)
                        }
                    } else {
                        appendLog("  ❌ Erreur batch $index: $error")
                        if (index == total) {
                            appendLog("Génération terminée avec des erreurs.")
                            setBusy(false)
                        }
                    }
                }
            }
        }
    }

    // ── Planifier les actions ──────────────────────────────────

    private fun planActions() {
        val targetUrl = binding.etTargetUrl.text.toString().trim()
        if (targetUrl.isEmpty()) {
            Toast.makeText(this, "Entrez l'URL de la page Facebook", Toast.LENGTH_SHORT).show()
            return
        }

        setBusy(true)
        appendLog("Planification des actions...")

        // Récupérer les profils actifs
        supabase.getAccountsByStatus("pending") { accounts ->
            runOnUiThread {
                if (accounts.isNullOrEmpty()) {
                    appendLog("❌ Aucun profil trouvé. Générez d'abord les profils.")
                    setBusy(false)
                    return@runOnUiThread
                }

                appendLog("✅ ${accounts.size} profils trouvés")
                appendLog("Planification de ${accounts.size * 3} actions (like + comment + subscribe)...")

                val actions = ActionPlanner.planActions(accounts, targetUrl)

                // Insérer en batches de 100
                val batchSize = 100
                val totalBatches = (actions.size + batchSize - 1) / batchSize
                var batchIndex = 0

                for (i in 0 until totalBatches) {
                    val start = i * batchSize
                    val end = minOf(start + batchSize, actions.size)
                    val batch = actions.subList(start, end)
                    batchIndex++

                    supabase.insertActions(batch) { success, error ->
                        runOnUiThread {
                            if (success) {
                                appendLog("  ✅ Batch $batchIndex/$totalBatches OK (${batch.size} actions)")
                                if (batchIndex == totalBatches) {
                                    appendLog("📅 ${actions.size} actions planifiées sur 7 jours !")
                                    loadStats()
                                    setBusy(false)
                                }
                            } else {
                                appendLog("  ❌ Erreur batch $batchIndex: $error")
                                if (batchIndex == totalBatches) {
                                    appendLog("Planification terminée avec des erreurs.")
                                    setBusy(false)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // ── Exécuter les actions ───────────────────────────────────

    private fun executeActions() {
        setBusy(true)
        appendLog("⚡ Exécution des actions dues...")

        val executor = ActionExecutor(supabase) { done, failed, total ->
            runOnUiThread {
                if (total == 0) {
                    appendLog("Aucune action à exécuter pour le moment.")
                } else {
                    appendLog("✅ $done réussies, $failed échouées (sur $total)")
                }
                loadStats()
                setBusy(false)
            }
        }

        executor.executeDueActions()
    }

    // ── Stats ──────────────────────────────────────────────────

    private fun loadStats() {
        supabase.countAccounts { count ->
            runOnUiThread {
                binding.tvAccountCount.text = count.toString()
            }
        }

        supabase.countPendingActions { count ->
            runOnUiThread {
                binding.tvPendingActions.text = count.toString()
            }
        }

        supabase.getTodayStats { stats ->
            runOnUiThread {
                val done = stats?.let { it.likesDone + it.commentsDone + it.subscribesDone } ?: 0
                binding.tvDoneToday.text = done.toString()
            }
        }
    }

    // ── Utils ──────────────────────────────────────────────────

    private fun appendLog(message: String) {
        val timestamp = LocalDateTime.now().format(logFormatter)
        val current = binding.tvLog.text.toString()
        binding.tvLog.text = "[$timestamp] $message\n$current"
    }

    private fun setBusy(busy: Boolean) {
        binding.progressBar.visibility = if (busy) View.VISIBLE else View.GONE
        binding.btnGenerate.isEnabled = !busy
        binding.btnPlan.isEnabled = !busy
        binding.btnExecute.isEnabled = !busy
    }
}
