package com.my.stock.updates.domain.model


data class Stock(
    val symbol: String,
    val price: Double,
    val previousPrice: Double,
    val description: String
) {
    val change: Double get() = price - previousPrice
    val changePercent: Double get() = if (previousPrice != 0.0) (change / previousPrice) * 100 else 0.0
    val isUp: Boolean get() = change >= 0
}


val STOCK_DESCRIPTIONS = mapOf(
    "AAPL" to "Apple Inc. designs and sells smartphones, personal computers, tablets, wearables and accessories worldwide.",
    "GOOG" to "Alphabet Inc. offers online advertising services, search engine, cloud computing, and software products.",
    "TSLA" to "Tesla, Inc. designs, develops, manufactures and sells electric vehicles and energy storage systems.",
    "AMZN" to "Amazon.com Inc. engages in the retail sale of consumer products and subscriptions in North America and internationally.",
    "MSFT" to "Microsoft Corporation develops and supports software, services, devices and solutions worldwide.",
    "NVDA" to "NVIDIA Corporation provides graphics, compute and networking solutions across gaming, professional visualization, and data center markets.",
    "META" to "Meta Platforms Inc. develops products that enable people to connect and share through mobile devices, PCs, and other surfaces.",
    "BRK" to "Berkshire Hathaway Inc. engages in insurance, freight rail transportation, and utility businesses.",
    "JPM" to "JPMorgan Chase & Co. operates as a financial services company worldwide across investment banking and commercial banking.",
    "JNJ" to "Johnson & Johnson researches, develops, manufactures and sells healthcare products worldwide.",
    "V" to "Visa Inc. operates as a payments technology company worldwide, facilitating digital payments.",
    "PG" to "Procter & Gamble Company provides branded consumer packaged goods to consumers in North America and internationally.",
    "UNH" to "UnitedHealth Group Incorporated operates as a diversified healthcare company in the United States.",
    "HD" to "The Home Depot Inc. operates as a home improvement retailer in the United States, Canada and Mexico.",
    "MA" to "Mastercard Incorporated, a technology company, provides transaction processing and other payment-related products.",
    "DIS" to "The Walt Disney Company operates as an entertainment company worldwide across media networks, parks and products.",
    "NFLX" to "Netflix Inc. provides entertainment services offering TV series, documentaries, feature films and games.",
    "PYPL" to "PayPal Holdings Inc. operates a technology platform that enables digital payments and commerce globally.",
    "INTC" to "Intel Corporation designs, develops, manufactures and sells computer components and related products.",
    "AMD" to "Advanced Micro Devices Inc. operates as a semiconductor company providing computing and graphics solutions.",
    "CRM" to "Salesforce Inc. provides customer relationship management technology that brings companies and customers together.",
    "ORCL" to "Oracle Corporation offers products and services that address enterprise information technology environments.",
    "UBER" to "Uber Technologies Inc. develops and operates proprietary technology applications in the United States and internationally.",
    "SPOT" to "Spotify Technology S.A. provides audio streaming subscription services worldwide.",
    "COIN" to "Coinbase Global Inc. provides financial infrastructure and technology for the crypto economy."
)

val INITIAL_PRICES = mapOf(
    "AAPL" to 189.30, "GOOG" to 141.80, "TSLA" to 245.50, "AMZN" to 178.25,
    "MSFT" to 378.90, "NVDA" to 875.40, "META" to 485.60, "BRK" to 362.10,
    "JPM" to 198.75, "JNJ" to 152.40, "V" to 275.30, "PG" to 158.90,
    "UNH" to 524.60, "HD" to 342.80, "MA" to 452.30, "DIS" to 89.75,
    "NFLX" to 628.40, "PYPL" to 62.30, "INTC" to 43.80, "AMD" to 178.50,
    "CRM" to 298.70, "ORCL" to 125.40, "UBER" to 78.90, "SPOT" to 248.60,
    "COIN" to 198.30
)

