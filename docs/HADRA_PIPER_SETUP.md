# SawtDZ — backend Daridja réel (Hadra Piper)

Le projet Android contient déjà l'éditeur, les profils de voix, l'historique, le lecteur WAV et un client backend. Le mode aperçu Android est une voix système générique, pas la Daridja. Cette configuration relie l'app au vrai modèle ONNX **Hadra-TTS-piper**.

## Backend gratuit sur PC/Colab/HF Spaces

Python 3.11 recommandé, connexion internet au premier lancement, puis stockage cache du modèle.

```bash
pip install -r docs/requirements.txt
export BEAUTIZY_MODEL=hadra_tts_piper
export PIPER_MODEL_REPO=touati-kamel/Hadra-TTS-piper
uvicorn docs.beautizy_tts_server:app --host 0.0.0.0 --port 8000
```

Le serveur découvre le fichier ONNX et télécharge ses poids + config Hugging Face lors de la première synthèse. Si le dépôt contient plusieurs ONNX, définir `PIPER_MODEL_FILENAME` avec le nom exact du fichier voulu. Aucun son factice n'est généré : si les poids ou le runtime manquent, l'API renvoie une erreur claire.

Pour Docker :
```bash
docker build -f docs/Dockerfile.tts -t sawtdz-hadra .
docker run -p 8000:8000 sawtdz-hadra
```

## Relier l'application Android

1. Ouvrir BEAUTIZY SAWT DZ → onglet **Moteur**.
2. Adapter : **Serveur BEAUTIZY (FastAPI)**.
3. URL : adresse du backend avec HTTPS en production, ou IP LAN du PC pour un test local.
4. Enregistrer et tester la connexion.
5. Dans Studio, écrire la Daridja et appuyer sur **Générer la voix**. Le WAV authentique s'ajoute à l'historique et s'exporte.

L'app transmet les styles au serveur : dynamique → kahwa (speaker 0), homme pro → rawi (speaker 1), élégante/chaleureuse → loubna (speaker 2). Les IDs supposent que le checkpoint Hadra Piper publie bien ces trois locuteurs dans son fichier de config; vérifier la config du modèle avant production.

## Licence / prudence

Le dépôt modèle déclare MIT, mais les datasets d'entraînement sont distincts : vérifier leurs droits et conserver notices/attributions avant toute campagne commerciale. Modèle source : https://huggingface.co/touati-kamel/Hadra-TTS-piper

**Important :** cette intégration est un backend réel, pas un moteur ONNX embarqué dans l'APK. Il faut un serveur joignable pour générer; une version totalement offline sur OPPO A18 nécessiterait de porter Piper/espeak-ng dans Android, d'intégrer et tester les modèles natifs et d'assurer leur téléchargement initial.
