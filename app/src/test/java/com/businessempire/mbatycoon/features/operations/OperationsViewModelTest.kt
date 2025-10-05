package com.businessempire.mbatycoon.features.operations

import app.cash.turbine.test
import com.businessempire.mbatycoon.core.domain.models.operations.*
import com.businessempire.mbatycoon.game.engine.operations.*
import com.google.common.truth.Truth.assertThat
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import kotlinx.datetime.LocalDateTime
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OperationsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var productionPlanningSystem: ProductionPlanningSystem
    private lateinit var inventoryManagementSystem: InventoryManagementSystem
    private lateinit var supplyChainOptimizationSystem: SupplyChainOptimizationSystem
    private lateinit var qualityControlSystem: QualityControlSystem
    private lateinit var viewModel: OperationsViewModel

    @Before
    fun setup() {
        productionPlanningSystem = mockk()
        inventoryManagementSystem = mockk()
        supplyChainOptimizationSystem = mockk()
        qualityControlSystem = mockk()

        // Setup default mock behaviors
        setupMockDefaults()

        viewModel = OperationsViewModel(
            productionPlanningSystem,
            inventoryManagementSystem,
            supplyChainOptimizationSystem,
            qualityControlSystem
        )
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `initial state has loading true and empty data`() = runTest {
        assertThat(viewModel.uiState.value.isLoading).isTrue()
        assertThat(viewModel.uiState.value.productionLines).isEmpty()
        assertThat(viewModel.uiState.value.inventoryItems).isEmpty()
        assertThat(viewModel.uiState.value.suppliers).isEmpty()
    }

    @Test
    fun `create production schedule updates state with schedule and success message`() = runTest {
        // Given
        val mockSchedule = mockk<ProductionSchedule>()
        val mockOrders = listOf(mockk<ProductionOrder>())

        coEvery {
            productionPlanningSystem.createProductionSchedule(any(), any(), 30)
        } returns mockSchedule

        // When
        viewModel.createProductionSchedule(30)

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.productionSchedule).isEqualTo(mockSchedule)
            assertThat(state.productionOrders).isEqualTo(mockOrders)
            assertThat(state.successMessage).isNotNull()
            assertThat(state.isCreatingSchedule).isFalse()
            assertThat(state.lastOperation).isEqualTo(OperationType.CREATE_SCHEDULE)
        }

        coVerify { productionPlanningSystem.createProductionSchedule(any(), any(), 30) }
    }

    @Test
    fun `calculate OEE updates state with calculation results`() = runTest {
        // Given
        val lineId = "line_1"
        val mockOEE = mockk<OEECalculation>()

        coEvery {
            productionPlanningSystem.calculateOverallEquipmentEffectiveness(any(), 30)
        } returns mockOEE

        // When
        viewModel.calculateOEE(lineId, 30)

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.oeeCalculation).isEqualTo(mockOEE)
            assertThat(state.successMessage).isNotNull()
            assertThat(state.isCalculatingOEE).isFalse()
        }

        coVerify { productionPlanningSystem.calculateOverallEquipmentEffectiveness(any(), 30) }
    }

    @Test
    fun `optimize inventory updates state with optimization results`() = runTest {
        // Given
        val mockOptimization = mockk<InventoryOptimizationResult>()

        coEvery {
            inventoryManagementSystem.optimizeInventoryLevels(any())
        } returns mockOptimization

        // When
        viewModel.optimizeInventory()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.inventoryOptimization).isEqualTo(mockOptimization)
            assertThat(state.successMessage).isNotNull()
            assertThat(state.isOptimizingInventory).isFalse()
        }

        coVerify { inventoryManagementSystem.optimizeInventoryLevels(any()) }
    }

    @Test
    fun `optimize supply chain updates state with optimization results`() = runTest {
        // Given
        val mockOptimization = mockk<SupplyChainNetworkOptimization>()
        val mockFacilities = listOf(mockk<Facility>())

        coEvery {
            supplyChainOptimizationSystem.optimizeSupplyChainNetwork(any(), any(), any())
        } returns mockOptimization

        // When
        viewModel.optimizeSupplyChain()

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.supplyChainOptimization).isEqualTo(mockOptimization)
            assertThat(state.facilities).isEqualTo(mockFacilities)
            assertThat(state.successMessage).isNotNull()
            assertThat(state.isOptimizingSupplyChain).isFalse()
        }

        coVerify { supplyChainOptimizationSystem.optimizeSupplyChainNetwork(any(), any(), any()) }
    }

    @Test
    fun `perform quality inspection updates state with inspection results`() = runTest {
        // Given
        val mockInspection = mockk<QualityInspection>()

        coEvery {
            qualityControlSystem.performQualityInspection(any(), any(), any(), any(), any(), any())
        } returns mockInspection

        // When
        viewModel.performQualityInspection("item_1", "batch_1", 50, "Inspector")

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.lastInspection).isEqualTo(mockInspection)
            assertThat(state.successMessage).isNotNull()
            assertThat(state.isPerformingInspection).isFalse()
        }

        coVerify {
            qualityControlSystem.performQualityInspection("item_1", "batch_1", InspectionType.VARIABLE, 50, any(), "Inspector")
        }
    }

    @Test
    fun `implement Six Sigma project updates state with project details`() = runTest {
        // Given
        val mockProject = mockk<SixSigmaProject>()

        coEvery {
            qualityControlSystem.implementSixSigmaProject(any(), any(), any(), any(), any())
        } returns mockProject

        // When
        viewModel.implementSixSigmaProject("Process", 0.05, 0.001, "Leader", BigDecimal(50000))

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.sixSigmaProject).isEqualTo(mockProject)
            assertThat(state.successMessage).isNotNull()
        }

        coVerify {
            qualityControlSystem.implementSixSigmaProject("Process", 0.05, 0.001, "Leader", BigDecimal(50000))
        }
    }

    @Test
    fun `clear error sets error to null`() = runTest {
        // Given
        viewModel.uiState.value.copy(error = "Test error")

        // When
        viewModel.clearError()

        // Then
        assertThat(viewModel.uiState.value.error).isNull()
    }

    @Test
    fun `clear success message sets message to null`() = runTest {
        // Given
        viewModel.uiState.value.copy(successMessage = "Test message")

        // When
        viewModel.clearSuccessMessage()

        // Then
        assertThat(viewModel.uiState.value.successMessage).isNull()
    }

    @Test
    fun `retry last operation calls appropriate method based on last operation`() = runTest {
        // Given
        viewModel.uiState.value.copy(lastOperation = OperationType.CALCULATE_OEE)

        // When
        viewModel.retryLastOperation()

        // Then
        coVerify { productionPlanningSystem.calculateOverallEquipmentEffectiveness(any(), any()) }
    }

    @Test
    fun `calculate EOQ updates state with EOQ calculation`() = runTest {
        // Given
        val mockEOQ = mockk<EOQCalculation>()

        coEvery {
            inventoryManagementSystem.calculateEOQ(any())
        } returns mockEOQ

        // When
        viewModel.calculateEOQ("item_1")

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.eoqCalculation).isEqualTo(mockEOQ)
        }

        coVerify { inventoryManagementSystem.calculateEOQ(any()) }
    }

    @Test
    fun `implement JIT updates state with JIT implementation`() = runTest {
        // Given
        val mockJIT = mockk<JITImplementation>()

        coEvery {
            inventoryManagementSystem.implementJIT(any())
        } returns mockJIT

        // When
        viewModel.implementJIT("item_1")

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.jitImplementation).isEqualTo(mockJIT)
        }

        coVerify { inventoryManagementSystem.implementJIT(any()) }
    }

    @Test
    fun `select supplier updates state with supplier selection result`() = runTest {
        // Given
        val mockSelection = mockk<SupplierSelectionResult>()
        val requirements = mockk<SupplierRequirements>()

        coEvery {
            supplyChainOptimizationSystem.optimizeSupplierSelection(any(), any())
        } returns mockSelection

        // When
        viewModel.selectSupplier(requirements)

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.supplierSelection).isEqualTo(mockSelection)
        }

        coVerify { supplyChainOptimizationSystem.optimizeSupplierSelection(requirements, any()) }
    }

    @Test
    fun `perform root cause analysis updates state with analysis results`() = runTest {
        // Given
        val mockAnalysis = mockk<RootCauseAnalysis>()
        val defectData = listOf(mockk<DefectData>())

        coEvery {
            qualityControlSystem.performRootCauseAnalysis(any(), any())
        } returns mockAnalysis

        // When
        viewModel.performRootCauseAnalysis(DefectType.DIMENSIONAL, defectData)

        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            assertThat(state.rootCauseAnalysis).isEqualTo(mockAnalysis)
        }

        coVerify { qualityControlSystem.performRootCauseAnalysis(DefectType.DIMENSIONAL, defectData) }
    }

    private fun setupMockDefaults() {
        // Mock successful operations
        coEvery { productionPlanningSystem.createProductionSchedule(any(), any(), any()) } returns mockk()
        coEvery { productionPlanningSystem.calculateOverallEquipmentEffectiveness(any(), any()) } returns mockk()
        coEvery { productionPlanningSystem.optimizeProductionCapacity(any(), any(), any()) } returns mockk()
        coEvery { productionPlanningSystem.calculateProductionMetrics(any()) } returns mockk()

        coEvery { inventoryManagementSystem.calculateEOQ(any()) } returns mockk()
        coEvery { inventoryManagementSystem.implementJIT(any()) } returns mockk()
        coEvery { inventoryManagementSystem.optimizeInventoryLevels(any()) } returns mockk()
        coEvery { inventoryManagementSystem.calculateInventoryMetrics(any()) } returns mockk()

        coEvery { supplyChainOptimizationSystem.optimizeSupplierSelection(any(), any()) } returns mockk()
        coEvery { supplyChainOptimizationSystem.optimizeSupplyChainNetwork(any(), any(), any()) } returns mockk()
        coEvery { supplyChainOptimizationSystem.calculateSupplyChainMetrics(any()) } returns mockk()

        coEvery { qualityControlSystem.performQualityInspection(any(), any(), any(), any(), any(), any()) } returns mockk()
        coEvery { qualityControlSystem.implementSixSigmaProject(any(), any(), any(), any(), any()) } returns mockk()
        coEvery { qualityControlSystem.performRootCauseAnalysis(any(), any()) } returns mockk()
        coEvery { qualityControlSystem.calculateQualityMetrics(any(), any(), any()) } returns mockk()
    }
}

// Test helper for Dispatchers
class MainDispatcherRule(
    private val testDispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) {
        Dispatchers.setMain(testDispatcher)
    }

    override fun finished(description: Description) {
        Dispatchers.resetMain()
    }
}