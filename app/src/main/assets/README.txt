Place the trained model files here:

1. gemma_2b_mobile.tflite - The TensorFlow Lite model file
2. vocab.txt - The vocabulary file (optional, model has built-in vocab)

To generate these files:
1. Go to the training/ directory
2. Run: python train_model.py
3. Copy output/gemma_2b_mobile.tflite to this directory
4. Copy output/vocab.txt to this directory (optional)

Note: The app will work with rule-based fallback if model files are not present.

