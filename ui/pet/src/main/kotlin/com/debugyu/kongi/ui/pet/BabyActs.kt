/*
 * Copyright 2026 MinGyu
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.debugyu.kongi.ui.pet

import com.debugyu.kongi.domain.pet.model.KongiStage

/** The acts of [KongiStage.Baby]; see [StageActs]. */
internal object BabyActs : StageActs {
    override val bodyWithoutArms = Layer(
        top = 20,
        art = """
            ............ooo..........ooo............
            ...........okkkooooooooookkko...........
            ...........okooonnnnnnnnoooko...........
            ...........okonnnnnnnnnnnaoko...........
            ............onnnnnnnnnnnnnao............
            ...........onnnnnnnnnnnnnnnao...........
            ...........onnnnnnnnnnnnnnnao...........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........onnnnnnnnnnnnnnnnnao..........
            ...........onnnnnnnnnnnnnnnao...........
            ...........oannnnnnnnnnnnnnao...........
            ............oannnnnnnnnnnnao............
            .............oaaannnnnnaaao.............
            ..............oooaaaaaaooo..............
            ..............oanoooooonao..............
            ...............oaaannaaao...............
            ...............ooooaaoooo...............
            ...............ooo.oo.ooo...............
        """,
    )

    private val Book = Prop(left = 8, top = 30, art = SharedProps.BOOK)

    /** A glass of water in both paws, and a bottle of water beside Kongi. */
    private val Glass = Prop(
        left = 12,
        top = 24,
        art = """
            ..........................oooo...
            ..........................oWWo...
            ..........................oooo...
            ..........................onno...
            .........................onnnno..
            ........................onnnnnno.
            .......................onnnnnnnno
            ...oooooooooo..........occcccccco
            ...onnnnnnnno..........ownwwwwwWo
            .oooccccccccooo........ownwwwwwWo
            okkkowwwwwwokkko.......ownwwwwwWo
            okkkowwwwwwokkko.......ownwwwwwWo
            .oooonwwwwWoooo........ownwwwwwWo
            ....onwwwwWo...........ownwwwwwWo
            .....oooooo............owwwwwwwWo
            ........................oooooooo.
        """,
    )

    /** Both arms, stretched up. */
    private val RaisedArms = Prop(
        left = 6,
        top = 16,
        art = """
            okooo..................oooko
            okooo..................oooko
            okooo..................oooko
            .okooo................oooko.
            .okooo................oooko.
            .okooo................oooko.
            .okooo................oooko.
            ..okooo..............oooko..
            ..okooo..............oooko..
            ..okooo..............oooko..
            ..okooo..............oooko..
            ...okooo............oooko...
            ...okooo............oooko...
            ...okooo............oooko...
            ....okooo..........oooko....
            ....okooo..........oooko....
            .....okooo........oooko.....
            ......okooo......oooko......
            ......okooo......oooko......
            .......okooo....oooko.......
        """,
    )

    /** A barbell, the paws closed around its bar. */
    private val Barbell = Prop(
        left = -5,
        top = 10,
        art = """
            .....ooo..................................ooo.....
            ....owwwo................................owwwo....
            .oo.owwwo...oo......................oo...owwwo.oo.
            oTToowwwo..okko....................okko..owwwooTTo
            oTToowwwoookkkkooooooooooooooooooookkkkooowwwooTTo
            oTToowwwoookkkkoeeeeeeeeeeeeeeeeeeokkkkooowwwooTTo
            oTToowwwooeokkoeeeeeeeeeeeeeeeeeeeeokkoeoowwwooTTo
            oTToowwwoooooooooooooooooooooooooooooooooowwwooTTo
            oTToowwwo................................owwwooTTo
            .oo.owwwo................................owwwo.oo.
            ....owwwo................................owwwo....
            .....ooo..................................ooo.....
        """,
    )

    /** A red kerchief around the head and a broom of twigs in the right paw, sweeping up dust. */
    private val Broom = Prop(
        left = 12,
        top = 7,
        art = """
            .....................obbo.........................
            .....................obbo.........................
            .....................obbo.........................
            .....................obbo.........................
            .....................obbo.........................
            ......................obbo........................
            ......................obbo........................
            ......................obbo........................
            ......................obbo........................
            ......................obbo........................
            .......................obbo.......................
            ...ooooooooo...........obbo.......................
            .oofffffffffoo.........obbo.......................
            offffffffffffoo.oo.oo..obbo.......................
            offfffffffffffooffofo..obbo.......................
            offhfffhfffhfffofffo....obbo......................
            ooooooooooooooooooffo...obbo......................
            ..................oo....obbo......................
            .....................oooobbo......................
            ....................okkkobbo......................
            ..................ookkkkoobbo..........nn.........
            .................okkkkkkoobbo.....................
            ................okkkkkoo.obbo.......nn............
            ..............ookkkkko.oooooo.....................
            .............okkkkkko.orrrrrro....................
            .............okkkkoo..oooooooo....................
            .............okkko...oyysyysyyo...................
            .............oooo...oyysyyysyyyo..................
            ....................oysyyysyyysyo...............nn
            ...................oyysyyysyyysyyo................
            ...................oysyyyysyyyysyo................
            ...................oyo.oyo.oyo.oyo................
            ....................o...o...o...o..nn.............
            ..............................................nn..
        """,
    )

    private val Litter = Prop(left = 49, top = 31, art = SharedProps.LITTER)

    /** A low desk with a notebook on it, and a long pencil writing. */
    private val Desk = Prop(
        left = 3,
        top = 21,
        art = """
            ..................................o..
            .................................opp.
            ................................opppo
            ...............................oeepo.
            ..............................oyyeo..
            .............................oyyyo...
            ............................oyyyo....
            ...........................oyyyo.....
            ..........................oyyyo......
            .........................oyyyo.......
            ........................oyyyo........
            ........................yyyo.........
            ..ooo.oooooooooooooooooobyo.ooo......
            .okkkoohhhhhhhhhohhhhhobohookkko.....
            .okkkoohsssssshhohssssoohhookkko.....
            oooooooooooooooooooooooooooooooooo...
            oddddddddddddddddddddddddddddddddo...
            oooooooooooooooooooooooooooooooooo...
            ...oDDo....................oDDo......
            ...oooo....................oooo......
        """,
    )

    /** The band of the headphones, around the back of the head. */
    private val Headband = Prop(
        left = 8,
        top = 18,
        art = """
            .........oooooo.........
            ......oooffffffooo......
            ....oofffoooooofffoo....
            ...offfoo......oofffo...
            ..offoo..........ooffo..
            .offo..............offo.
            .ofo................ofo.
            ofo..................ofo
            ofo..................ofo
            ofo..................ofo
            ooo..................ooo
        """,
    )

    /** The headphones, a cup on each ear. */
    private val Headphones = Prop(
        left = 7,
        top = 24,
        art = """
            ..o....................o..
            .ofo..................ofo.
            orffo................offro
            orffo................offro
            orffo................offro
            orffo................offro
            orffo................offro
            .ofo..................ofo.
            ..o....................o..
        """,
    )

    private val BigNote = Prop(left = 36, top = 20, art = SharedProps.BIG_NOTE)

    private val SmallNote = Prop(left = -2, top = 19, art = SharedProps.SMALL_NOTE)

    /** Foam around the mouth, and a toothbrush in the right paw. */
    private val Toothbrush = Prop(
        left = 14,
        top = 31,
        art = """
            .c......ncnco...ooo.
            cnc.....ncncooookkko
            .c......gggggggokkko
            ........ooooooookkko
            ..........okkkkkkoo.
            ..........okkkooo...
            ..........oooo......
        """,
    )

    /** A large and a small soap bubble on either side of the head. */
    private val RisingBubbles = Prop(
        left = 0,
        top = 18,
        art = """
            ..................................cc.
            .................................cnnc
            ..ccc............................cnnc
            .cnnnc............................cc.
            cnnnnnc..............................
            cnnnnnc..............................
            cnnnnnc..............................
            .cnnnc...............................
            ..ccc................................
        """,
    )

    private val SinkingBubble = Prop(left = 4, top = 13, art = SharedProps.SINKING_BUBBLE)

    /** A bamboo shoot in both paws. */
    private val BambooShoot = Prop(
        left = 12,
        top = 31,
        art = """
            ........o........
            .......ogo.......
            .ooo..ogglo..ooo.
            okkko.osbgo.okkko
            okkkoossbbdookkko
            .ooo.obbsddo.ooo.
            ....osssbbddo....
            ....obbbsdddo....
            .....ooooooo.....
        """,
    )

    private val ShootCrumbs = Prop(left = 5, top = 30, art = SharedProps.SHOOT_CRUMBS)

    /** A slice of watermelon in both paws. */
    private val Watermelon = Prop(
        left = 9,
        top = 31,
        art = """
            ...ooooo.......ooooo...
            ...olhffo.....offhlo...
            .ooolhfffooooofffhlooo.
            okkkolhffofffoffhlokkko
            okkkoolhhfffffhhlookkko
            .ooo..oglhhhhhlgo..ooo.
            .......ooooooooo.......
        """,
    )

    private val SeedsRight = Prop(left = 32, top = 24, art = SharedProps.SEEDS_RIGHT)

    private val SeedLeft = Prop(left = 4, top = 26, art = SharedProps.SEED_LEFT)

    /** A roasted sweet potato in both paws, half peeled. */
    private val SweetPotato = Prop(
        left = 13,
        top = 31,
        art = """
            ......ooo......
            .....oyyyo.....
            .ooooyyhyyoooo.
            okkkoyyryyokkko
            okkkoryrryokkko
            .oooorfrrroooo.
            .....orrro.....
            ......ooo......
        """,
    )

    private val PotatoSteam = Prop(left = 4, top = 22, art = SharedProps.POTATO_STEAM)

    /** An ice pop in both paws. */
    private val IcePop = Prop(
        left = 13,
        top = 31,
        art = """
            ....ooooo......
            ....oncccoo....
            .oooonccccoooo.
            okkkonccwwokkko
            okkkonccwwokkko
            .ooooccwwwoooo.
            ....ooooooo....
            ......obo......
            ......ooo......
        """,
    )

    private val Frost = Prop(left = 0, top = 19, art = SharedProps.FROST)

    private val Shivers = Prop(left = 6, top = 27, art = SharedProps.SHIVERS)

    private val StrawberryCake = Prop(left = 12, top = 33, art = SharedProps.SMALL_STRAWBERRY_CAKE)

    private val BigHeart = Prop(left = -3, top = 20, art = SharedProps.BIG_HEART)

    private val SmallHeart = Prop(left = 35, top = 21, art = SharedProps.SMALL_HEART)

    override val scenes = mapOf(
        KongiAct.Read to ActScene(
            things = listOf(Thing(Book)),
        ),
        KongiAct.Drink to ActScene(
            lift = 1,
            things = listOf(Thing(Glass)),
        ),
        KongiAct.Exercise to ActScene(
            behind = listOf(Thing(RaisedArms, stepY = -1)),
            things = listOf(Thing(Barbell, stepY = -1)),
        ),
        KongiAct.Sweep to ActScene(
            arms = Arms.Left,
            things = listOf(
                Thing(Broom),
                Thing(Litter, stepX = 1),
            ),
        ),
        KongiAct.Write to ActScene(
            lift = 1,
            things = listOf(Thing(Desk)),
        ),
        KongiAct.Listen to ActScene(
            arms = Arms.Both,
            behind = listOf(Thing(Headband)),
            things = listOf(
                Thing(Headphones),
                Thing(BigNote, stepY = 1),
                Thing(SmallNote, stepY = -1),
            ),
        ),
        KongiAct.BrushTeeth to ActScene(
            arms = Arms.Left,
            things = listOf(
                Thing(Toothbrush),
                Thing(RisingBubbles, stepY = -1),
                Thing(SinkingBubble, stepY = 1),
            ),
        ),
        KongiAct.EatBambooShoot to ActScene(
            lift = 1,
            things = listOf(
                Thing(BambooShoot),
                Thing(ShootCrumbs, stepY = 1),
            ),
        ),
        KongiAct.EatWatermelon to ActScene(
            lift = 1,
            things = listOf(
                Thing(Watermelon),
                Thing(SeedsRight, stepX = 1, stepY = -1),
                Thing(SeedLeft, stepX = -1, stepY = -1),
            ),
        ),
        KongiAct.EatSweetPotato to ActScene(
            lift = 1,
            things = listOf(
                Thing(SweetPotato),
                Thing(PotatoSteam, stepY = -1),
            ),
        ),
        KongiAct.EatIcePop to ActScene(
            lift = 1,
            things = listOf(
                Thing(IcePop),
                Thing(Frost, stepY = 1),
                Thing(Shivers, stepY = -1),
            ),
        ),
        KongiAct.EatStrawberryCake to ActScene(
            lift = 1,
            things = listOf(
                Thing(StrawberryCake),
                Thing(BigHeart, stepY = -1),
                Thing(SmallHeart, stepY = 1),
            ),
        ),
    )
}
