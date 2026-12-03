package com.example.audio

interface CosmoAudioSink {
    fun setSettings(music: Boolean, sfx: Boolean)
    fun setEnvironment(planetOrder: Int, isBossActive: Boolean)
    fun startAmbientMusic()
    fun stopAmbientMusic()
    fun playMineHit()
    fun playBlockBreak()
    fun playBlockPlace()
    fun playAttack()
    fun playCraft()
    fun playDamage()
    fun playBossRoar()
    fun playRocketLaunch()
    fun playLevelUp()
    fun playBlaster() {}
    fun playReload() {}
    fun playThrow() {}
    fun playBottleBreak() {}
    fun playCartoonBonk() {}
}

object NoOpAudioSink : CosmoAudioSink {
    override fun setSettings(music: Boolean, sfx: Boolean) {}
    override fun setEnvironment(planetOrder: Int, isBossActive: Boolean) {}
    override fun startAmbientMusic() {}
    override fun stopAmbientMusic() {}
    override fun playMineHit() {}
    override fun playBlockBreak() {}
    override fun playBlockPlace() {}
    override fun playAttack() {}
    override fun playCraft() {}
    override fun playDamage() {}
    override fun playBossRoar() {}
    override fun playRocketLaunch() {}
    override fun playLevelUp() {}
    override fun playBlaster() {}
    override fun playReload() {}
    override fun playThrow() {}
    override fun playBottleBreak() {}
    override fun playCartoonBonk() {}
}
