# BEAUTIZY SAWT AI — Guide d'installation, licences & backend Daridja

## 1. Philosophie du projet

**Beautizy Sawt** est une application Android studio (Jetpack Compose, Material 3, Gold & Coal `#121212` / `#D4AF37` / `#F6F0E7`) fonctionnant **à 0 DA** :

- **Aucun Firebase payant**
- **Aucune API commerciale obligatoire**
- **Aucune fausse génération IA** : tant qu'un backend daridja réel n'est pas connecté, l'application affiche clairement le badge **MODE DÉMO**. Un aperçu optionnel utilisant la voix système Android (`TextToSpeech.synthesizeToFile`) est strictement étiqueté **Aperçu système · non-Daridja** pour permettre de tester le minutage, le lecteur waveform et l'export WAV.

---

## 2. Audit vérifié des licences des modèles Daridja

| Modèle | Dépôt Hugging Face | Architecture | Licence vérifiée | Usage commercial BEAUTIZY |
|---|---|---|---|---|
| **Hadra-TTS-piper** | `touati-kamel/Hadra-TTS-piper` | VITS / ONNX compact (Piper) | **MIT License** | **Autorisé** (conserver la notice MIT et vérifier tout composant amont). |
| **KasbahTTS-V0** | `Voice213/KasbahTTS-V0` | F5-TTS (base Habibi-TTS ALG en Apache 2.0) | **MIT License** | **Autorisé** pour les poids HF (attention : vérifier les droits de chaque voix de référence ; le cloud managé Voice213 a ses propres CGU). |
| **EL-HARRACHI-Lite** | `algerian-nlp/EL-HARRACHI-Lite` | Kokoro / StyleTTS2 léger | **algerian-nlp-community-model-1.0** | **NON COMMERCIAL uniquement** — tout usage pour une entreprise (y compris tests internes / évaluations) exige un accord écrit payant préalable. |
| **Hadra-TTS-xtts** | `touati-kamel/Hadra-TTS-xtts` | Coqui XTTS-v2 | **Coqui CPML 1.0.0** | **NON COMMERCIAL uniquement** — recherche / usage personnel / éducatif. |

---

## 3. Démarrer un backend vocal gratuit (PC local ou Google Colab)

### Option A — Recommandée (CPU léger, licence MIT) : `Hadra-TTS-piper`

```bash
pip install -r docs/requirements.txt
pip install piper-tts

# Téléchargez les fichiers .onnx + .onnx.json depuis Hugging Face :
huggingface-cli download touati-kamel/Hadra-TTS-piper --local-dir ./models/hadra_piper

# Lancez le serveur FastAPI :
export BEAUTIZY_MODEL=hadra_tts_piper
export PIPER_MODEL_PATH=./models/hadra_piper/modele.onnx
uvicorn docs.beautizy_tts_server:app --host 0.0.0.0 --port 8000
```

### Option B — Haute expressivité (GPU gratuit Colab/Kaggle, licence MIT) : `KasbahTTS-V0`

1. Téléchargez `Voice213/KasbahTTS-V0` depuis Hugging Face.
2. Fournissez un court extrait audio `.wav` (5–10 s) d'une voix **autorisée par écrit**.
3. Définissez `BEAUTIZY_MODEL=kasbah_tts_v0`, `KASBAH_CKPT_PATH`, `KASBAH_REF_WAV` et `KASBAH_REF_TEXT`.
4. Connectez l'URL HTTPS (via un tunnel gratuit type Cloudflare Tunnel ou votre IP LAN locale) dans l'onglet **Moteur** de l'app.

### Option C — Hugging Face Inference Endpoint

Dans l'onglet **Moteur** de l'application :
- Connecteur : **Hugging Face Inference**
- URL : `https://api-inference.huggingface.co/models/<namespace>/<modele>`
- Token Bearer (optionnel mais recommandé pour éviter la limitation de débit) : token gratuit *Read* généré dans votre compte Hugging Face.

---

## 4. Test rapide de la chaîne complète

1. Vérifier que le serveur répond :
   ```bash
   curl http://localhost:8000/health
   ```
2. Sur votre téléphone Android (même Wi-Fi), ouvrez **Beautizy Sawt** → onglet **Moteur**.
3. Saisissez `http://<IP_DE_VOTRE_PC>:8000`, choisissez **Serveur BEAUTIZY (FastAPI)** puis touchez **Enregistrer & Tester la connexion**.
4. Une fois le badge vert **CONNECTÉ** affiché en haut, retournez dans **Studio**, normalisez votre script daridja, puis générez et téléchargez votre fichier **WAV** exploitable dans CapCut, Premiere Pro, DaVinci Resolve ou Canva.

---

## 5. Bonnes pratiques éthiques & droits vocaux

- Ne jamais cloner une voix humaine sans **autorisation écrite explicite** de la personne.
- Utilisez l'onglet **Voix** pour archiver vos identités vocales autorisées avec la date et la référence de consentement.
- Conservez toujours les fichiers `LICENSE` des modèles MIT / Apache 2.0 dans vos archives de production.
