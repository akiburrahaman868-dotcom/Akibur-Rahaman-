package com.example.model

enum class ConnectorCategory {
    AI_MODELS,
    CREATIVE,
    INFRASTRUCTURE
}

data class AiConnector(
    val id: String,
    val name: String,
    val subtitle: String,
    val initial: String,
    val category: ConnectorCategory,
    val isConnected: Boolean = false,
    val apiKey: String = "",
    val description: String = "",
    val latencyMs: Int = 18,
    val tokenRate: String = "140 t/s"
)

val defaultConnectors = listOf(
    AiConnector(
        id = "gemini",
        name = "Gemini",
        subtitle = "Google's Gemini - MYRA's Core",
        initial = "G",
        category = ConnectorCategory.AI_MODELS,
        isConnected = true,
        description = "Multimodal reasoning and neural understanding engine.",
        latencyMs = 12,
        tokenRate = "185 t/s"
    ),
    AiConnector(
        id = "groq",
        name = "Groq",
        subtitle = "Ultra fast AI inference.",
        initial = "G",
        category = ConnectorCategory.AI_MODELS,
        isConnected = true,
        description = "LPU inference engine delivering near-zero latency streaming.",
        latencyMs = 8,
        tokenRate = "540 t/s"
    ),
    AiConnector(
        id = "openai",
        name = "OpenAI",
        subtitle = "GPT models, Functions.",
        initial = "O",
        category = ConnectorCategory.AI_MODELS,
        isConnected = false,
        description = "State of the art generative intelligence and structured outputs.",
        latencyMs = 45,
        tokenRate = "120 t/s"
    ),
    AiConnector(
        id = "claude",
        name = "Claude",
        subtitle = "Anthropic's Claude - Reasoning",
        initial = "C",
        category = ConnectorCategory.AI_MODELS,
        isConnected = false,
        description = "High-nuance reasoning and complex instruction following.",
        latencyMs = 52,
        tokenRate = "110 t/s"
    ),
    AiConnector(
        id = "deepseek",
        name = "DeepSeek-V3",
        subtitle = "High-efficiency open reasoning",
        initial = "D",
        category = ConnectorCategory.AI_MODELS,
        isConnected = true,
        description = "MoE architecture optimized for algorithmic thinking and coding.",
        latencyMs = 28,
        tokenRate = "260 t/s"
    ),
    AiConnector(
        id = "perplexity",
        name = "Perplexity",
        subtitle = "Real-time web-aware",
        initial = "P",
        category = ConnectorCategory.AI_MODELS,
        isConnected = false,
        description = "Live web citation and grounded real-time data verification.",
        latencyMs = 60,
        tokenRate = "95 t/s"
    ),
    AiConnector(
        id = "tavily",
        name = "Tavily",
        subtitle = "Deep web research",
        initial = "T",
        category = ConnectorCategory.AI_MODELS,
        isConnected = false,
        description = "Autonomous search agent tailored for comprehensive research.",
        latencyMs = 75,
        tokenRate = "80 t/s"
    ),
    AiConnector(
        id = "mistral",
        name = "Mistral Large",
        subtitle = "European high-reasoning frontier",
        initial = "M",
        category = ConnectorCategory.AI_MODELS,
        isConnected = false,
        description = "Multilingual flagship model with precise function orchestration.",
        latencyMs = 38,
        tokenRate = "150 t/s"
    ),
    AiConnector(
        id = "cohere",
        name = "Cohere Command",
        subtitle = "Enterprise RAG & embeddings",
        initial = "C",
        category = ConnectorCategory.AI_MODELS,
        isConnected = false,
        description = "Specialized for enterprise search, reranking, and grounded chats.",
        latencyMs = 30,
        tokenRate = "130 t/s"
    ),
    AiConnector(
        id = "ollama",
        name = "Ollama Local",
        subtitle = "On-device offline neural weights",
        initial = "O",
        category = ConnectorCategory.AI_MODELS,
        isConnected = false,
        description = "Local on-device execution for privacy-first zero-cloud pipelines.",
        latencyMs = 5,
        tokenRate = "45 t/s"
    ),
    // Creative Models
    AiConnector(
        id = "elevenlabs",
        name = "ElevenLabs",
        subtitle = "AI voice generation & realistic TTS",
        initial = "E",
        category = ConnectorCategory.CREATIVE,
        isConnected = true,
        description = "Hyper-realistic voice synthesis and custom voice cloning.",
        latencyMs = 40,
        tokenRate = "Voice Streaming"
    ),
    AiConnector(
        id = "midjourney",
        name = "Midjourney Hub",
        subtitle = "Photorealistic image generation",
        initial = "M",
        category = ConnectorCategory.CREATIVE,
        isConnected = false,
        description = "Generative aesthetic image creation and visual synthesis.",
        latencyMs = 1200,
        tokenRate = "Render Queue"
    ),
    AiConnector(
        id = "runway",
        name = "Runway Gen-3",
        subtitle = "Cinematic video generation",
        initial = "R",
        category = ConnectorCategory.CREATIVE,
        isConnected = false,
        description = "High-fidelity cinematic generative video synthesis engine.",
        latencyMs = 3400,
        tokenRate = "Video Stream"
    ),
    AiConnector(
        id = "stability",
        name = "Stability AI",
        subtitle = "Stable Diffusion 3.5 Turbo",
        initial = "S",
        category = ConnectorCategory.CREATIVE,
        isConnected = false,
        description = "Ultra-fast photorealistic diffusion and texture generation.",
        latencyMs = 850,
        tokenRate = "4 Image/sec"
    ),
    AiConnector(
        id = "whisper",
        name = "Whisper Neural",
        subtitle = "Multi-language speech recognition",
        initial = "W",
        category = ConnectorCategory.CREATIVE,
        isConnected = true,
        description = "Zero-shot acoustic speech-to-text with auto dialect detection.",
        latencyMs = 15,
        tokenRate = "Real-time"
    ),
    // Infrastructure
    AiConnector(
        id = "pinecone",
        name = "Pinecone Vector",
        subtitle = "High-dimension vector index",
        initial = "P",
        category = ConnectorCategory.INFRASTRUCTURE,
        isConnected = false,
        description = "Managed semantic vector database for associative long-term memory.",
        latencyMs = 14,
        tokenRate = "Index Sync"
    ),
    AiConnector(
        id = "langchain",
        name = "LangChain Agents",
        subtitle = "Autonomous tool calling chains",
        initial = "L",
        category = ConnectorCategory.INFRASTRUCTURE,
        isConnected = false,
        description = "Composable agent graphs for multi-step reasoning and memory retrieval.",
        latencyMs = 25,
        tokenRate = "Graph Trace"
    ),
    AiConnector(
        id = "huggingface",
        name = "Hugging Face",
        subtitle = "Inference API & open models",
        initial = "H",
        category = ConnectorCategory.INFRASTRUCTURE,
        isConnected = false,
        description = "Hub of over 500,000 specialized open-source checkpoints.",
        latencyMs = 50,
        tokenRate = "Auto Hub"
    ),
    AiConnector(
        id = "replicate",
        name = "Replicate Cloud",
        subtitle = "Serverless GPU node runner",
        initial = "R",
        category = ConnectorCategory.INFRASTRUCTURE,
        isConnected = false,
        description = "Run machine learning models in the cloud with API scale.",
        latencyMs = 90,
        tokenRate = "Cold Boot: 0s"
    ),
    AiConnector(
        id = "weaviate",
        name = "Weaviate RAG",
        subtitle = "Hybrid neural search engine",
        initial = "W",
        category = ConnectorCategory.INFRASTRUCTURE,
        isConnected = false,
        description = "Hybrid keyword + vector database with built-in neural reranking.",
        latencyMs = 20,
        tokenRate = "Sharded"
    )
)
