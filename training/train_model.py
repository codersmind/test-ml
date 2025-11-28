"""
Training script for Mobile Gemma 2B model for Social Media guidance
Supports: Twitter, Facebook, WhatsApp, Instagram
This script prepares training data and converts model to TensorFlow Lite
"""

import tensorflow as tf
import numpy as np
import json
import os
from pathlib import Path

# Training data for Twitter and Facebook guidance
TRAINING_DATA = [
    # Twitter - Open
    {"text": "open twitter", "intent": 0},
    {"text": "launch twitter app", "intent": 0},
    {"text": "start twitter", "intent": 0},
    {"text": "open twitter x", "intent": 0},
    
    # Twitter - Post
    {"text": "how to post on twitter", "intent": 1},
    {"text": "post a tweet", "intent": 1},
    {"text": "publish tweet", "intent": 1},
    {"text": "create tweet", "intent": 1},
    {"text": "write tweet", "intent": 1},
    {"text": "compose tweet", "intent": 1},
    {"text": "share on twitter", "intent": 1},
    
    # Twitter - Like
    {"text": "like a tweet", "intent": 2},
    {"text": "how to like on twitter", "intent": 2},
    {"text": "heart a tweet", "intent": 2},
    {"text": "favorite tweet", "intent": 2},
    
    # Twitter - Chat
    {"text": "send message on twitter", "intent": 3},
    {"text": "dm someone", "intent": 3},
    {"text": "chat on twitter", "intent": 3},
    {"text": "direct message", "intent": 3},
    {"text": "message someone twitter", "intent": 3},
    
    # Facebook - Open
    {"text": "open facebook", "intent": 4},
    {"text": "launch facebook app", "intent": 4},
    {"text": "start facebook", "intent": 4},
    
    # Facebook - Post
    {"text": "how to post on facebook", "intent": 5},
    {"text": "create facebook post", "intent": 5},
    {"text": "share on facebook", "intent": 5},
    {"text": "publish facebook post", "intent": 5},
    {"text": "write facebook post", "intent": 5},
    
    # Facebook - Like
    {"text": "like a facebook post", "intent": 6},
    {"text": "how to like on facebook", "intent": 6},
    {"text": "thumbs up facebook", "intent": 6},
    
    # Facebook - Chat
    {"text": "send message on facebook", "intent": 7},
    {"text": "chat on facebook", "intent": 7},
    {"text": "facebook messenger", "intent": 7},
    {"text": "message someone facebook", "intent": 7},
    
    # WhatsApp - Open
    {"text": "open whatsapp", "intent": 8},
    {"text": "launch whatsapp app", "intent": 8},
    {"text": "start whatsapp", "intent": 8},
    
    # WhatsApp - Send Message
    {"text": "send whatsapp message", "intent": 9},
    {"text": "how to send message on whatsapp", "intent": 9},
    {"text": "message someone on whatsapp", "intent": 9},
    {"text": "text someone whatsapp", "intent": 9},
    {"text": "chat on whatsapp", "intent": 9},
    
    # WhatsApp - Create Group
    {"text": "create whatsapp group", "intent": 10},
    {"text": "how to make group on whatsapp", "intent": 10},
    {"text": "new whatsapp group", "intent": 10},
    {"text": "add group whatsapp", "intent": 10},
    
    # WhatsApp - Status
    {"text": "whatsapp status", "intent": 11},
    {"text": "how to post status on whatsapp", "intent": 11},
    {"text": "update whatsapp status", "intent": 11},
    {"text": "view whatsapp status", "intent": 11},
    
    # Instagram - Open
    {"text": "open instagram", "intent": 12},
    {"text": "launch instagram app", "intent": 12},
    {"text": "start instagram", "intent": 12},
    
    # Instagram - Post
    {"text": "how to post on instagram", "intent": 13},
    {"text": "post photo on instagram", "intent": 13},
    {"text": "share photo instagram", "intent": 13},
    {"text": "upload instagram post", "intent": 13},
    {"text": "create instagram post", "intent": 13},
    
    # Instagram - Story
    {"text": "instagram story", "intent": 14},
    {"text": "how to post story on instagram", "intent": 14},
    {"text": "create instagram story", "intent": 14},
    {"text": "add to story instagram", "intent": 14},
    
    # Instagram - Like
    {"text": "like instagram post", "intent": 15},
    {"text": "how to like on instagram", "intent": 15},
    {"text": "heart instagram post", "intent": 15},
    
    # Instagram - Chat
    {"text": "send message on instagram", "intent": 16},
    {"text": "dm on instagram", "intent": 16},
    {"text": "chat on instagram", "intent": 16},
    {"text": "instagram direct message", "intent": 16},
    
    # General
    {"text": "search", "intent": 17},
    {"text": "find something", "intent": 17},
    {"text": "look for", "intent": 17},
    {"text": "follow someone", "intent": 18},
    {"text": "follow account", "intent": 18},
]

# Vocabulary from common words
VOCABULARY = [
    "<PAD>", "open", "twitter", "facebook", "whatsapp", "instagram", "post", "tweet", "like", "chat", 
    "message", "dm", "publish", "share", "comment", "follow", "search", 
    "find", "send", "compose", "write", "button", "tap", "click", "icon", 
    "heart", "reply", "retweet", "profile", "feed", "home", "explore", 
    "notifications", "launch", "start", "create", "favorite", "direct", 
    "someone", "thumbs", "up", "messenger", "app", "how", "to", "a", "on",
    "group", "status", "story", "photo", "video", "picture", "text", "view",
    "update", "new", "make", "add", "upload", "reels", 
    "the", "for", "with", "<UNK>"
]

def create_tokenizer():
    """Create simple tokenizer"""
    vocab_dict = {word: idx for idx, word in enumerate(VOCABULARY)}
    return vocab_dict

def tokenize_text(text, tokenizer, max_length=128):
    """Tokenize text to sequence of integers"""
    words = text.lower().split()
    tokens = [tokenizer.get(word, tokenizer["<UNK>"]) for word in words]
    # Pad or truncate
    if len(tokens) > max_length:
        tokens = tokens[:max_length]
    else:
        tokens = tokens + [tokenizer["<PAD>"]] * (max_length - len(tokens))
    return tokens

def prepare_training_data():
    """Prepare training data"""
    tokenizer = create_tokenizer()
    
    X = []
    y = []
    
    for item in TRAINING_DATA:
        tokens = tokenize_text(item["text"], tokenizer)
        X.append(tokens)
        y.append(item["intent"])
    
    return np.array(X, dtype=np.int32), np.array(y, dtype=np.int32), tokenizer

def create_simple_model(vocab_size, max_length, num_classes):
    """Create a simple neural network model"""
    model = tf.keras.Sequential([
        tf.keras.layers.Embedding(vocab_size, 64, input_length=max_length),
        tf.keras.layers.GlobalAveragePooling1D(),
        tf.keras.layers.Dense(128, activation='relu'),
        tf.keras.layers.Dropout(0.5),
        tf.keras.layers.Dense(64, activation='relu'),
        tf.keras.layers.Dense(num_classes, activation='softmax')
    ])
    
    model.compile(
        optimizer='adam',
        loss='sparse_categorical_crossentropy',
        metrics=['accuracy']
    )
    
    return model

def train_model():
    """Train the model"""
    print("Preparing training data...")
    X, y, tokenizer = prepare_training_data()
    
    print(f"Training data shape: {X.shape}")
    print(f"Labels shape: {y.shape}")
    
    vocab_size = len(VOCABULARY)
    max_length = 128
    num_classes = 20  # Number of intent labels (updated for WhatsApp, Instagram, etc.)
    
    print("Creating model...")
    model = create_simple_model(vocab_size, max_length, num_classes)
    
    print("Training model...")
    # Since we have limited data, we'll use all for training
    # In production, split into train/val/test
    model.fit(X, y, epochs=50, batch_size=8, verbose=1)
    
    # Save tokenizer
    print("Saving tokenizer...")
    os.makedirs("output", exist_ok=True)
    with open("output/vocab.json", "w") as f:
        json.dump(tokenizer, f)
    
    # Convert to TensorFlow Lite
    print("Converting to TensorFlow Lite...")
    converter = tf.lite.TFLiteConverter.from_keras_model(model)
    converter.optimizations = [tf.lite.Optimize.DEFAULT]
    
    # Quantize to int8 for smaller size
    def representative_dataset():
        for i in range(10):
            yield [X[i:i+1]]
    
    converter.representative_dataset = representative_dataset
    converter.target_spec.supported_ops = [tf.lite.OpsSet.TFLITE_BUILTINS_INT8]
    converter.inference_input_type = tf.int8
    converter.inference_output_type = tf.int8
    
    tflite_model = converter.convert()
    
    # Save TFLite model
    output_path = "output/gemma_2b_mobile.tflite"
    with open(output_path, "wb") as f:
        f.write(tflite_model)
    
    print(f"Model saved to {output_path}")
    print(f"Model size: {len(tflite_model) / 1024 / 1024:.2f} MB")
    
    # Save vocabulary file for Android
    vocab_path = "output/vocab.txt"
    with open(vocab_path, "w") as f:
        for word in VOCABULARY:
            f.write(f"{word}\n")
    
    print(f"Vocabulary saved to {vocab_path}")
    
    return model

if __name__ == "__main__":
    print("Starting model training...")
    model = train_model()
    print("Training complete!")
    print("\nNext steps:")
    print("1. Copy output/gemma_2b_mobile.tflite to app/src/main/assets/")
    print("2. Copy output/vocab.txt to app/src/main/assets/")

