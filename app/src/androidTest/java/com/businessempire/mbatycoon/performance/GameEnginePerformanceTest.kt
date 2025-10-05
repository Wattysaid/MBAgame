package com.businessempire.mbatycoon.performance

import androidx.benchmark.junit4.BenchmarkRule
import androidx.benchmark.junit4.measureRepeated
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.businessempire.mbatycoon.game.engine.FinancialCalculator
import com.ionspin.kotlin.bignum.decimal.BigDecimal
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class GameEnginePerformanceTest {
    
    @get:Rule
    val benchmarkRule = BenchmarkRule()
    
    @Test
    fun benchmark_npv_calculation() {
        val calculator = FinancialCalculator()
        val initialInvestment = BigDecimal(100000)
        val cashFlows = List(10) { BigDecimal(15000) }
        val discountRate = 0.1
        
        benchmarkRule.measureRepeated {
            calculator.calculateNPV(initialInvestment, cashFlows, discountRate)
        }
    }
    
    @Test
    fun benchmark_game_tick() {
        // Measure time for complete game tick
        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                // Setup
                val engine = setupGameEngine()
            }
            
            // Measure
            engine.processTick()
        }
    }
    
    @Test
    fun benchmark_database_query() {
        benchmarkRule.measureRepeated {
            runWithTimingDisabled {
                // Setup database
                val dao = setupDao()
            }
            
            // Measure query performance
            dao.getCompany("test_id")
        }
    }
}