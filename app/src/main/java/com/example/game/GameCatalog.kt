package com.example.game

import com.example.data.UserWorkshop
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.random.Random

object GameCatalog {

    val upgrades: List<UpgradeDefinition> = listOf(
        UpgradeDefinition(
            id = "driver",
            name = "Electric Torque Driver",
            category = UpgradeCategory.TOOLS,
            description = "Motorized precision bits extract and seal chassis screws dramatically faster.",
            baseCost = 140L,
            costMultiplier = 1.65,
            statLabel = "Torque Speed",
            statValuePerLevel = listOf("1.0x", "1.35x", "1.7x", "2.1x", "2.6x")
        ),
        UpgradeDefinition(
            id = "solder",
            name = "PID Micro-Solder Station",
            category = UpgradeCategory.TOOLS,
            description = "Tight temperature control widens the sweet spot and shields pads from scorching.",
            baseCost = 170L,
            costMultiplier = 1.7,
            statLabel = "Melt Window",
            statValuePerLevel = listOf("50°C", "68°C", "84°C", "100°C", "120°C")
        ),
        UpgradeDefinition(
            id = "multimeter",
            name = "True-RMS Multimeter",
            category = UpgradeCategory.TOOLS,
            description = "Instant continuity readings and glowing fault-rail hint rings at Lv 3+.",
            baseCost = 150L,
            costMultiplier = 1.6,
            statLabel = "Probe Hints",
            statValuePerLevel = listOf("Manual", "Fast", "Hint Glow", "Auto-Lock", "X-Ray Rail")
        ),
        UpgradeDefinition(
            id = "cleaner",
            name = "ESD Air Blaster & Spatula",
            category = UpgradeCategory.TOOLS,
            description = "Clears packed heatsink dust and spreads silver thermal paste effortlessly.",
            baseCost = 130L,
            costMultiplier = 1.6,
            statLabel = "Flow Power",
            statValuePerLevel = listOf("1.0x", "1.35x", "1.7x", "2.15x", "2.7x")
        ),
        UpgradeDefinition(
            id = "mat",
            name = "Pro ESD Silicone Mat",
            category = UpgradeCategory.BENCH,
            description = "Magnetic screw compartments cut chaos and add customer patience time.",
            baseCost = 180L,
            costMultiplier = 1.7,
            statLabel = "Bonus Time",
            statValuePerLevel = listOf("+0s", "+10s", "+20s", "+30s", "+42s")
        ),
        UpgradeDefinition(
            id = "parts",
            name = "Bulk Parts Carousel",
            category = UpgradeCategory.BENCH,
            description = "Wholesale OEM screens, batteries, caps, and fans slash component costs.",
            baseCost = 210L,
            costMultiplier = 1.75,
            statLabel = "Part Discount",
            statValuePerLevel = listOf("0%", "12%", "24%", "36%", "48%")
        ),
        UpgradeDefinition(
            id = "qa_dock",
            name = "QA Burn-In Test Dock",
            category = UpgradeCategory.SHOP,
            description = "Automated diagnostic rigs speed stress tests and raise customer quality tips.",
            baseCost = 240L,
            costMultiplier = 1.8,
            statLabel = "Tip Multiplier",
            statValuePerLevel = listOf("1.0x", "1.18x", "1.35x", "1.55x", "1.8x")
        ),
        UpgradeDefinition(
            id = "express",
            name = "Dual-Bay Express Sign",
            category = UpgradeCategory.SHOP,
            description = "Attracts flagship VIP jobs, boosts base payouts, and expands bench capacity.",
            baseCost = 280L,
            costMultiplier = 1.85,
            statLabel = "Payout Boost",
            statValuePerLevel = listOf("1.0x", "1.14x", "1.28x", "1.44x", "1.62x")
        )
    )

    val scenarios: List<ScenarioDefinition> = listOf(
        ScenarioDefinition(
            id = "morning_rush",
            title = "Morning Rush",
            subtitle = "Commuters dropped cracked and dead phones right at open. Move fast for tips.",
            difficultyLabel = "Easy",
            difficulty = 1,
            categories = listOf(DeviceCategory.PHONE),
            ticketCount = 3,
            payoutMultiplier = 1.1,
            timePerTicketBonusSec = 10,
            unlockDay = 1
        ),
        ScenarioDefinition(
            id = "cafe_spill",
            title = "Cafe Liquid Spill",
            subtitle = "Espresso-soaked phones and ultrabooks need careful probing and micro-soldering.",
            difficultyLabel = "Medium",
            difficulty = 2,
            categories = listOf(DeviceCategory.PHONE, DeviceCategory.COMPUTER),
            ticketCount = 3,
            payoutMultiplier = 1.35,
            timePerTicketBonusSec = 5,
            unlockDay = 1
        ),
        ScenarioDefinition(
            id = "thermal_meltdown",
            title = "Streamer's Meltdown",
            subtitle = "Overheating laptops and gaming consoles howling before a live tournament.",
            difficultyLabel = "Medium",
            difficulty = 2,
            categories = listOf(DeviceCategory.COMPUTER, DeviceCategory.CONSOLE),
            ticketCount = 3,
            payoutMultiplier = 1.45,
            timePerTicketBonusSec = 0,
            unlockDay = 1
        ),
        ScenarioDefinition(
            id = "arcade_rescue",
            title = "Console Solder Rescue",
            subtitle = "Bent HDMI ports, blown fuses, and drifted sticks demanding steady iron control.",
            difficultyLabel = "Hard",
            difficulty = 3,
            categories = listOf(DeviceCategory.CONSOLE),
            ticketCount = 4,
            payoutMultiplier = 1.65,
            timePerTicketBonusSec = -5,
            unlockDay = 2
        ),
        ScenarioDefinition(
            id = "night_shift_pro",
            title = "Night Shift Pro",
            subtitle = "High-payout mixed flagship phones, workstations, and consoles under pressure.",
            difficultyLabel = "Expert",
            difficulty = 3,
            categories = listOf(DeviceCategory.PHONE, DeviceCategory.COMPUTER, DeviceCategory.CONSOLE),
            ticketCount = 4,
            payoutMultiplier = 1.9,
            timePerTicketBonusSec = -10,
            unlockDay = 3
        )
    )

    private val customerNames = listOf(
        "Maya Lin", "Carlos Vega", "Priya Patel", "Jordan Brooks", "Hana Sato",
        "Devon Reid", "Elena Ruiz", "Omar Hassan", "Chloe Park", "Samir Shah",
        "Nadia Kim", "Lucas Meyer", "Tessa Grant", "Aiden Cole"
    )

    private data class DeviceBlueprint(
        val name: String,
        val category: DeviceCategory,
        val symptom: String,
        val basePayout: Long,
        val baseTimeSec: Int,
        val difficulty: Int,
        val screwPositions: List<Pair<Float, Float>>,
        val probes: List<ProbeNode>,
        val faults: List<FaultTask>,
        val qaChecks: List<QaCheck>
    )

    private val blueprints = listOf(
        // PHONES
        DeviceBlueprint(
            name = "AeroPhone X",
            category = DeviceCategory.PHONE,
            symptom = "Shattered OLED & shuts down at 38%",
            basePayout = 135L,
            baseTimeSec = 105,
            difficulty = 1,
            screwPositions = listOf(
                0.16f to 0.14f, 0.84f to 0.14f,
                0.16f to 0.86f, 0.84f to 0.86f
            ),
            probes = listOf(
                ProbeNode("p1", "V_BAT", 0.30f, 0.36f, "3.85V", "2.91V", faulty = true),
                ProbeNode("p2", "DISP_5V", 0.72f, 0.28f, "5.00V", "0.00V", faulty = true),
                ProbeNode("p3", "SPK_IO", 0.68f, 0.74f, "1.80V", "1.79V", faulty = false),
                ProbeNode("p4", "USB_CC", 0.34f, 0.78f, "5.05V", "5.04V", faulty = false)
            ),
            faults = listOf(
                FaultTask(
                    id = "batt",
                    title = "Swollen Li-Ion Cell",
                    detail = "Swap degraded cell before it lifts the midframe.",
                    kind = FaultKind.PART_SWAP,
                    partName = "3800mAh Li-Ion Battery",
                    partOptions = listOf("3800mAh Li-Ion Battery", "DDR5 16GB SODIMM", "HDMI 2.1 Port"),
                    partCost = 22L,
                    xFraction = 0.35f, yFraction = 0.56f
                ),
                FaultTask(
                    id = "disp_flex",
                    title = "Cracked Display Connector",
                    detail = "Reflow the cold solder joint on the OLED rail.",
                    kind = FaultKind.SOLDER,
                    partName = "OLED Flex Solder Pad",
                    partOptions = listOf("OLED Flex Solder Pad"),
                    partCost = 10L,
                    xFraction = 0.70f, yFraction = 0.30f
                )
            ),
            qaChecks = listOf(
                QaCheck("touch", "Digitizer Sweep", "Touch Grid", "100% OK"),
                QaCheck("chg", "Charge Current", "USB-PD", "2.4A"),
                QaCheck("oled", "Color Uniformity", "Nit Check", "820 cd/m²")
            )
        ),
        DeviceBlueprint(
            name = "Pixelia 9 Pro",
            category = DeviceCategory.PHONE,
            symptom = "Coffee spill — no charge, overheating",
            basePayout = 165L,
            baseTimeSec = 115,
            difficulty = 2,
            screwPositions = listOf(
                0.15f to 0.13f, 0.85f to 0.13f,
                0.15f to 0.50f, 0.85f to 0.50f,
                0.15f to 0.87f, 0.85f to 0.87f
            ),
            probes = listOf(
                ProbeNode("p1", "USB_5V", 0.50f, 0.82f, "5.00V", "0.14V", faulty = true),
                ProbeNode("p2", "PMIC_C4", 0.66f, 0.36f, "1.20V", "0.02Ω", faulty = true),
                ProbeNode("p3", "CAM_CLK", 0.28f, 0.24f, "2.80V", "2.79V", faulty = false),
                ProbeNode("p4", "RF_ANT", 0.74f, 0.64f, "3.30V", "3.28V", faulty = false)
            ),
            faults = listOf(
                FaultTask(
                    id = "corrode",
                    title = "Corroded Logic Shield",
                    detail = "Clear dried residue and apply fresh cooling pad.",
                    kind = FaultKind.CLEAN_PASTE,
                    partName = "IPA Cleaning + Pad",
                    partOptions = listOf("IPA Cleaning + Pad"),
                    partCost = 8L,
                    xFraction = 0.50f, yFraction = 0.45f
                ),
                FaultTask(
                    id = "pmic_cap",
                    title = "Shorted PMIC Cap",
                    detail = "Melt and reflow the replacement ceramic capacitor.",
                    kind = FaultKind.SOLDER,
                    partName = "0402 Filter Cap",
                    partOptions = listOf("0402 Filter Cap"),
                    partCost = 14L,
                    xFraction = 0.66f, yFraction = 0.36f
                ),
                FaultTask(
                    id = "usbc",
                    title = "Burnt USB-C Sub-board",
                    detail = "Remove oxidized daughterboard and snap in OEM part.",
                    kind = FaultKind.PART_SWAP,
                    partName = "USB-C Fast-Charge Board",
                    partOptions = listOf("USB-C Fast-Charge Board", "Dual Fan Assembly", "Analog Stick Module"),
                    partCost = 26L,
                    xFraction = 0.50f, yFraction = 0.80f
                )
            ),
            qaChecks = listOf(
                QaCheck("short", "Rail Impedance", "Ground", "OL / Safe"),
                QaCheck("pd", "PD Negotiation", "Wattage", "27W Lock"),
                QaCheck("therm", "Idle Thermals", "PMIC", "34°C OK")
            )
        ),
        // COMPUTERS
        DeviceBlueprint(
            name = "NovaBook Air 15",
            category = DeviceCategory.COMPUTER,
            symptom = "Fan screams at 99°C & random BSOD",
            basePayout = 215L,
            baseTimeSec = 125,
            difficulty = 2,
            screwPositions = listOf(
                0.12f to 0.14f, 0.50f to 0.12f, 0.88f to 0.14f,
                0.12f to 0.86f, 0.50f to 0.88f, 0.88f to 0.86f
            ),
            probes = listOf(
                ProbeNode("p1", "CPU_VCORE", 0.35f, 0.34f, "1.12V", "1.12V", faulty = false),
                ProbeNode("p2", "RAM_VDD", 0.72f, 0.42f, "1.10V", "0.00V", faulty = true),
                ProbeNode("p3", "T_DIE", 0.44f, 0.48f, "48°C", "96°C", faulty = true),
                ProbeNode("p4", "NVME_3V", 0.70f, 0.72f, "3.30V", "3.31V", faulty = false)
            ),
            faults = listOf(
                FaultTask(
                    id = "heatsink",
                    title = "Clogged Dual Heatsink",
                    detail = "Vacuum dust blanket and spread fresh silver thermal paste.",
                    kind = FaultKind.CLEAN_PASTE,
                    partName = "Pro Thermal Paste",
                    partOptions = listOf("Pro Thermal Paste"),
                    partCost = 12L,
                    xFraction = 0.42f, yFraction = 0.38f
                ),
                FaultTask(
                    id = "ram",
                    title = "Dead DDR5 Memory Stick",
                    detail = "Extract failing DIMM module and seat matched replacement.",
                    kind = FaultKind.PART_SWAP,
                    partName = "DDR5 16GB SODIMM",
                    partOptions = listOf("OLED Screen Assembly", "DDR5 16GB SODIMM", "HDMI 2.1 Port"),
                    partCost = 36L,
                    xFraction = 0.72f, yFraction = 0.44f
                )
            ),
            qaChecks = listOf(
                QaCheck("mem", "RAM MemTest", "Errors", "0 Faults"),
                QaCheck("stress", "CPU Burn-In", "Peak Temp", "72°C OK"),
                QaCheck("rpm", "Fan Acoustic", "RPM", "2650 RPM")
            )
        ),
        DeviceBlueprint(
            name = "MiniCube Workstation",
            category = DeviceCategory.COMPUTER,
            symptom = "No POST after power surge",
            basePayout = 245L,
            baseTimeSec = 135,
            difficulty = 3,
            screwPositions = listOf(
                0.14f to 0.14f, 0.86f to 0.14f,
                0.14f to 0.50f, 0.86f to 0.50f,
                0.14f to 0.86f, 0.86f to 0.86f
            ),
            probes = listOf(
                ProbeNode("p1", "ATX_12V", 0.28f, 0.26f, "12.0V", "4.1V", faulty = true),
                ProbeNode("p2", "NVME_CLK", 0.66f, 0.66f, "3.30V", "0.00V", faulty = true),
                ProbeNode("p3", "VRM_HEAT", 0.50f, 0.32f, "52°C", "88°C", faulty = true),
                ProbeNode("p4", "LAN_2V5", 0.80f, 0.28f, "2.50V", "2.49V", faulty = false)
            ),
            faults = listOf(
                FaultTask(
                    id = "vrm_cap",
                    title = "Bulged VRM Capacitor",
                    detail = "Solder fresh solid-state capacitor onto the 12V rail.",
                    kind = FaultKind.SOLDER,
                    partName = "16V Solid Capacitor",
                    partOptions = listOf("16V Solid Capacitor"),
                    partCost = 18L,
                    xFraction = 0.28f, yFraction = 0.28f
                ),
                FaultTask(
                    id = "ssd",
                    title = "Failed NVMe Boot Drive",
                    detail = "Swap dead Gen4 SSD into the keyed M.2 slot.",
                    kind = FaultKind.PART_SWAP,
                    partName = "1TB NVMe Gen4 SSD",
                    partOptions = listOf("3800mAh Li-Ion Battery", "1TB NVMe Gen4 SSD", "Cooling Blower Fan"),
                    partCost = 42L,
                    xFraction = 0.66f, yFraction = 0.68f
                ),
                FaultTask(
                    id = "paste_pc",
                    title = "Baked IHS Thermal Paste",
                    detail = "Clean chalky paste and apply uniform metallic coat.",
                    kind = FaultKind.CLEAN_PASTE,
                    partName = "Arctic Compound",
                    partOptions = listOf("Arctic Compound"),
                    partCost = 10L,
                    xFraction = 0.50f, yFraction = 0.35f
                )
            ),
            qaChecks = listOf(
                QaCheck("post", "BIOS POST", "Boot Time", "3.4s OK"),
                QaCheck("nvme", "SSD Read/Write", "Seq Read", "6800 MB/s"),
                QaCheck("vrm", "12V Ripple Test", "Load", "12.02V")
            )
        ),
        // CONSOLES
        DeviceBlueprint(
            name = "StationX 5",
            category = DeviceCategory.CONSOLE,
            symptom = "White light, no HDMI signal on TV",
            basePayout = 230L,
            baseTimeSec = 130,
            difficulty = 2,
            screwPositions = listOf(
                0.13f to 0.14f, 0.87f to 0.14f,
                0.13f to 0.50f, 0.87f to 0.50f,
                0.13f to 0.86f, 0.87f to 0.86f
            ),
            probes = listOf(
                ProbeNode("p1", "HDMI_TX", 0.50f, 0.80f, "5.00V", "0.00V", faulty = true),
                ProbeNode("p2", "APU_DIE", 0.50f, 0.38f, "54°C", "92°C", faulty = true),
                ProbeNode("p3", "SSD_CTRL", 0.28f, 0.60f, "1.80V", "1.79V", faulty = false),
                ProbeNode("p4", "FAN_PWM", 0.78f, 0.30f, "3.30V", "3.28V", faulty = false)
            ),
            faults = listOf(
                FaultTask(
                    id = "hdmi_port",
                    title = "Sheared HDMI 2.1 Port",
                    detail = "Reflow all anchor legs with crisp precision heat.",
                    kind = FaultKind.SOLDER,
                    partName = "HDMI 2.1 Jack",
                    partOptions = listOf("HDMI 2.1 Jack"),
                    partCost = 20L,
                    xFraction = 0.50f, yFraction = 0.80f
                ),
                FaultTask(
                    id = "apu_clean",
                    title = "Dust-Choked APU Fin Stack",
                    detail = "Blow out carpet lint and refresh APU thermal interface.",
                    kind = FaultKind.CLEAN_PASTE,
                    partName = "Thermal Interface Kit",
                    partOptions = listOf("Thermal Interface Kit"),
                    partCost = 14L,
                    xFraction = 0.50f, yFraction = 0.38f
                )
            ),
            qaChecks = listOf(
                QaCheck("hdmi", "4K 120Hz Signal", "HDCP 2.3", "Locked"),
                QaCheck("fan", "Blower Load Test", "Temp", "68°C OK"),
                QaCheck("audio", "eARC Audio Out", "Channels", "7.1 Pass")
            )
        ),
        DeviceBlueprint(
            name = "SwitchGo OLED",
            category = DeviceCategory.CONSOLE,
            symptom = "Severe stick drift & blows fuse on dock",
            basePayout = 195L,
            baseTimeSec = 115,
            difficulty = 3,
            screwPositions = listOf(
                0.15f to 0.16f, 0.85f to 0.16f,
                0.15f to 0.84f, 0.85f to 0.84f
            ),
            probes = listOf(
                ProbeNode("p1", "JOY_X", 0.24f, 0.44f, "1.65V", "2.98V", faulty = true),
                ProbeNode("p2", "FUSE_F1", 0.72f, 0.66f, "0.4Ω", "OPEN", faulty = true),
                ProbeNode("p3", "OLED_VDD", 0.50f, 0.24f, "3.30V", "3.30V", faulty = false),
                ProbeNode("p4", "BATT_ID", 0.52f, 0.78f, "1.80V", "1.78V", faulty = false)
            ),
            faults = listOf(
                FaultTask(
                    id = "stick",
                    title = "Drifted Analog Module",
                    detail = "Swap worn potentiometer thumbstick with Hall-effect unit.",
                    kind = FaultKind.PART_SWAP,
                    partName = "Hall-Effect Stick",
                    partOptions = listOf("Hall-Effect Stick", "DDR5 16GB SODIMM", "USB-C Fast-Charge Board"),
                    partCost = 24L,
                    xFraction = 0.24f, yFraction = 0.44f
                ),
                FaultTask(
                    id = "fuse",
                    title = "Open Dock Power Fuse",
                    detail = "Bridge replacement SMD fuse at optimal solder temp.",
                    kind = FaultKind.SOLDER,
                    partName = "SMD 3A Micro-Fuse",
                    partOptions = listOf("SMD 3A Micro-Fuse"),
                    partCost = 10L,
                    xFraction = 0.72f, yFraction = 0.66f
                )
            ),
            qaChecks = listOf(
                QaCheck("stick_cal", "Stick Deadzone", "Drift", "0.0% OK"),
                QaCheck("dock", "Dock Video Out", "1080p60", "Synced"),
                QaCheck("charge", "Dock Charge", "Current", "1.9A OK")
            )
        )
    )

    fun generateShiftTickets(
        day: Int,
        workshop: UserWorkshop,
        random: Random = Random.Default
    ): List<RepairTicket> {
        val expressLv = workshop.upgradeLevel("express")
        val matLv = workshop.upgradeLevel("mat")
        val ticketCount = (3 + (expressLv - 1) / 2 + if (day >= 3) 1 else 0).coerceAtMost(5)
        val allowedCategories = when {
            day <= 1 -> listOf(DeviceCategory.PHONE, DeviceCategory.COMPUTER)
            else -> listOf(DeviceCategory.PHONE, DeviceCategory.COMPUTER, DeviceCategory.CONSOLE)
        }
        val pool = blueprints.filter { it.category in allowedCategories }
        val bonusTime = (matLv - 1) * 10 + if (matLv == 5) 2 else 0
        val dayScale = 1.0 + (day - 1) * 0.08
        val expressMult = 1.0 + (expressLv - 1) * 0.14 + if (expressLv == 5) 0.06 else 0.0

        return (0 until ticketCount).map { idx ->
            val bp = pool[random.nextInt(pool.size)]
            val vip = idx == ticketCount - 1 && (day >= 2 || expressLv >= 2)
            val payout = (bp.basePayout * dayScale * expressMult * if (vip) 1.35 else 1.0).roundToLong()
            val timeSec = (bp.baseTimeSec + bonusTime - if (vip) 15 else 0).coerceAtLeast(65)
            instantiateTicket(
                id = "day_${day}_t_${idx}_${System.currentTimeMillis()}_${random.nextInt(999)}",
                bp = bp,
                scenarioId = "career_day_$day",
                scenarioTitle = "Day $day Shift",
                payout = payout,
                timeSec = timeSec,
                vip = vip,
                customer = customerNames.random(random)
            )
        }
    }

    fun generateScenarioTickets(
        scenario: ScenarioDefinition,
        workshop: UserWorkshop,
        random: Random = Random.Default
    ): List<RepairTicket> {
        val expressLv = workshop.upgradeLevel("express")
        val matLv = workshop.upgradeLevel("mat")
        val pool = blueprints.filter { it.category in scenario.categories }
            .ifEmpty { blueprints }
        val bonusTime = (matLv - 1) * 10 + scenario.timePerTicketBonusSec
        val expressMult = 1.0 + (expressLv - 1) * 0.14 + if (expressLv == 5) 0.06 else 0.0

        return (0 until scenario.ticketCount).map { idx ->
            val bp = pool[idx % pool.size]
            val vip = idx == scenario.ticketCount - 1 && scenario.difficulty >= 2
            val payout = (bp.basePayout * scenario.payoutMultiplier * expressMult * if (vip) 1.25 else 1.0).roundToLong()
            val timeSec = (bp.baseTimeSec + bonusTime - if (vip) 12 else 0).coerceAtLeast(60)
            instantiateTicket(
                id = "sc_${scenario.id}_${idx}_${System.currentTimeMillis()}_${random.nextInt(999)}",
                bp = bp,
                scenarioId = scenario.id,
                scenarioTitle = scenario.title,
                payout = payout,
                timeSec = timeSec,
                vip = vip,
                customer = customerNames.random(random)
            )
        }
    }

    private fun instantiateTicket(
        id: String,
        bp: DeviceBlueprint,
        scenarioId: String,
        scenarioTitle: String,
        payout: Long,
        timeSec: Int,
        vip: Boolean,
        customer: String
    ): RepairTicket {
        return RepairTicket(
            id = id,
            customerName = customer,
            deviceName = bp.name,
            category = bp.category,
            scenarioId = scenarioId,
            scenarioTitle = scenarioTitle,
            symptom = bp.symptom,
            vip = vip,
            difficulty = bp.difficulty,
            basePayout = payout,
            totalTimeSec = timeSec,
            remainingTimeSec = timeSec,
            screws = bp.screwPositions.mapIndexed { i, (x, y) ->
                ScrewItem(id = i, xFraction = x, yFraction = y)
            },
            probeNodes = bp.probes.map { it.copy(probed = false) },
            faults = bp.faults.map {
                it.copy(
                    partOptions = it.partOptions.shuffled(),
                    completed = false,
                    solderTempC = 25f,
                    solderQuality = 0,
                    scorched = false,
                    dustRemoved = 0f,
                    pasteApplied = 0f,
                    oldRemoved = false,
                    selectedPart = null,
                    snappedIn = false
                )
            },
            qaChecks = bp.qaChecks.map { it.copy(passed = false, progress = 0f) }
        )
    }

    fun calculatePayout(ticket: RepairTicket, workshop: UserWorkshop): RepairPayoutResult {
        val partsLv = workshop.upgradeLevel("parts")
        val qaLv = workshop.upgradeLevel("qa_dock")
        val discount = ((partsLv - 1) * 0.12).coerceAtMost(0.48)
        val partsDeduction = (ticket.partsCostTotal * (1.0 - discount)).roundToLong()

        val scorchedCount = ticket.faults.count { it.scorched }
        val avgSolderQuality = ticket.faults
            .filter { it.kind == FaultKind.SOLDER }
            .map { it.solderQuality }
            .takeIf { it.isNotEmpty() }
            ?.average() ?: 100.0

        val rawQuality = (100 - ticket.mistakes * 8 - scorchedCount * 10 - ((100.0 - avgSolderQuality) * 0.25).roundToInt())
            .coerceIn(45, 100)
        val perfect = rawQuality >= 94 && scorchedCount == 0 && ticket.mistakes == 0

        val speedRatio = ticket.urgencyFraction
        val speedBonus = (ticket.basePayout * 0.35 * speedRatio).roundToLong()

        val tipMult = 1.0 + (qaLv - 1) * 0.18 + if (qaLv == 5) 0.08 else 0.0
        val qualityBonus = ((ticket.basePayout * (rawQuality / 100.0) * 0.22) * tipMult).roundToLong()

        val total = (ticket.basePayout + speedBonus + qualityBonus - partsDeduction).coerceAtLeast(35L)
        val xpGain = (45L + ticket.difficulty * 25L + if (perfect) 30L else 0L + if (ticket.vip) 20L else 0L)

        return RepairPayoutResult(
            deviceName = ticket.deviceName,
            category = ticket.category,
            basePayout = ticket.basePayout,
            speedBonus = speedBonus,
            qualityBonus = qualityBonus,
            partsDeduction = partsDeduction,
            totalPayout = total,
            xpGain = xpGain,
            qualityScore = rawQuality,
            durationSec = ticket.elapsedSec.coerceAtLeast(1),
            perfect = perfect
        )
    }

    fun driverSpeedMultiplier(workshop: UserWorkshop): Float =
        when (workshop.upgradeLevel("driver")) {
            1 -> 1.0f
            2 -> 1.35f
            3 -> 1.7f
            4 -> 2.1f
            else -> 2.6f
        }

    fun solderWindow(workshop: UserWorkshop): ClosedFloatingPointRange<Float> =
        when (workshop.upgradeLevel("solder")) {
            1 -> 310f..360f
            2 -> 300f..368f
            3 -> 292f..376f
            4 -> 285f..385f
            else -> 275f..395f
        }

    fun cleanerMultiplier(workshop: UserWorkshop): Float =
        when (workshop.upgradeLevel("cleaner")) {
            1 -> 1.0f
            2 -> 1.35f
            3 -> 1.7f
            4 -> 2.15f
            else -> 2.7f
        }

    fun qaSpeedMultiplier(workshop: UserWorkshop): Float =
        when (workshop.upgradeLevel("qa_dock")) {
            1 -> 1.0f
            2 -> 1.3f
            3 -> 1.65f
            4 -> 2.0f
            else -> 2.45f
        }
}
