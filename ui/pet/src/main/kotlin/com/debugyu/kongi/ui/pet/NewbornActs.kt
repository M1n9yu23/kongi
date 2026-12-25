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

/** The acts of [KongiStage.Newborn]; see [StageActs]. */
internal object NewbornActs : StageActs {
    override val bodyWithoutArms = Layer(
        top = 25,
        art = """
            ............ooo..........ooo............
            ...........okkkooooooooookkko...........
            ...........okooonnnnnnnnoooko...........
            ...........ooonnnnnnnnnnnnooo...........
            ...........onnnnnnnnnnnnnnnao...........
            ...........onnnnnnnnnnnnnnnao...........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........onnnnnnnnnnnnnnnnnao..........
            ...........onnnnnnnnnnnnnnnao...........
            ...........oaannnnnnnnnnnnaao...........
            ............ooaaannnnnnaaaoo............
            ..............oooaaaaaaooo..............
            .................oooooo.................
        """,
    )

    /** An open book with lines of writing, and a paw on each side of it. */
    private val Book = Prop(
        left = 8,
        top = 32,
        art = """
            ...oooooooo.oooooooo....
            ...ofhhhhhhohhhhhhfo....
            ...ofhsssshohssshhfo....
            .ooofhhhhhhohhhhhhfoooo.
            okkkohssshhohsssshfokkko
            okkkohhhhhhohhhhhhfokkko
            okkkoffffffofffffffokkko
            .oooooooooooooooooo.ooo.
        """,
    )

    /** A glass of water in both paws, and a bottle of water beside Kongi. */
    private val Glass = Prop(
        left = 12,
        top = 28,
        art = """
            ........................oooo..
            ........................oWWo..
            ........................onno..
            .......................onnnno.
            ...oooooooooo.........onnnnnno
            ...onnnnnnnno.........occcccco
            .oooccccccccooo.......onwwwwWo
            okkkowwwwwwokkko......onwwwwWo
            okkkowwwwwwokkko......onwwwwWo
            .oooonwwwwWoooo.......onwwwwWo
            ....onwwwwWo..........owwwwwWo
            .....oooooo............oooooo.
        """,
    )

    /** Both arms, stretched up. */
    private val RaisedArms = Prop(
        left = 2,
        top = 26,
        art = """
            oooo...........................oooo
            okkko.........................okkko
            okkkkoo.....................ookkkko
            okkkkkko...................okkkkkko
            .ookkkkko.................okkkkkoo.
            ...okkkkkoo.............ookkkkko...
            ....okkkkkko...........okkkkkko....
            .....ookkkko...........okkkkoo.....
            .......okkko...........okkko.......
            ........oooo...........oooo........
        """,
    )

    /** A dumbbell in each paw. */
    private val Barbell = Prop(
        left = -3,
        top = 21,
        art = """
            .oo.......oo.....................oo.......oo.
            owwo.....owwo...................owwo.....owwo
            owwo.ooo.owwo...................owwo.ooo.owwo
            owwookkkoowwo...................owwookkkoowwo
            owwookkkoowwo...................owwookkkoowwo
            owwookkkoowwo...................owwookkkoowwo
            owwo.ooo.owwo...................owwo.ooo.owwo
            owwo.....owwo...................owwo.....owwo
            .oo.......oo.....................oo.......oo.
        """,
    )

    /** A red kerchief around the head and a broom of twigs in the right paw, sweeping up dust. */
    private val Broom = Prop(
        left = 12,
        top = 16,
        art = """
            .....................oooo.....................
            .....................obbo.....................
            .....................obbo.....................
            .....................obbo.....................
            .....................obbo.....................
            .....................obbo.....................
            ......................obbo....................
            ...ooooooooo..........obbo....................
            .oofffffffffoo........obbo....................
            offffffffffffoo.oo.oo.obbo....................
            offfffffffffffooffofoooobo....................
            offhfffhfffhfffofffookkobbo...................
            oooooooooooooooooofokkkobbo.........nn........
            ..................okkkkoooo...................
            .................okkkkorrro......nn...........
            .................okkkoooooo...................
            ................okkkooysyyso..................
            ...............okkkkooysyyso..................
            ..............okkkkooyysysyyo.................
            ..............okkko.oysyysyyo.................
            ..............okko.oyysyysysyo..............nn
            ..............oooo.oysyyysyyso................
            ...................oyo.oyo.oyo................
            ....................o...o...o...nn............
        """,
    )

    private val Litter = Prop(left = 45, top = 31, art = SharedProps.LITTER)

    /** A low desk with a notebook on it, and a long pencil writing. */
    private val Desk = Prop(
        left = 5,
        top = 23,
        art = """
            ..............................o..
            .............................opp.
            ............................opppo
            ...........................oeepo.
            ..........................oyyeo..
            .........................oyyyo...
            ........................oyyyo....
            .......................oyyyo.....
            ......................oyyyo......
            ......................yyyo.......
            ..ooo.oooooooo.ooooooobyooo......
            .okkkoohhhhhhhohhhhhobookkko.....
            .okkkoohssssshohssshooookkko.....
            oooooooooooooooooooooooooooooo...
            oddddddddddddddddddddddddddddo...
            oooooooooooooooooooooooooooooo...
            ...oDDo................oDDo......
            ...oooo................oooo......
        """,
    )

    /** The band of the headphones, around the back of the head. */
    private val Headband = Prop(
        left = 8,
        top = 23,
        art = """
            ..........oooo..........
            ......ooooffffoooo......
            ....ooffffooooffffoo....
            ...offfooo....ooofffo...
            ..offoo..........ooffo..
            .offo..............offo.
            offo................offo
            ooo..................ooo
        """,
    )

    /** The headphones, a cup on each ear. */
    private val Headphones = Prop(
        left = 7,
        top = 27,
        art = """
            ..o....................o..
            .ofo..................ofo.
            orffo................offro
            orffo................offro
            orffo................offro
            orffo................offro
            .ofo..................ofo.
            ..o....................o..
        """,
    )

    private val BigNote = Prop(left = 36, top = 22, art = SharedProps.BIG_NOTE)

    private val SmallNote = Prop(left = -2, top = 21, art = SharedProps.SMALL_NOTE)

    /** Foam around the mouth, and a toothbrush in the right paw. */
    private val Toothbrush = Prop(
        left = 13,
        top = 34,
        art = """
            .cc......ncnco...ooo.
            cnnc.....ncncooookkko
            .........gggggggokkko
            .........ooooooookkko
            .............okkkooo.
            .............oooo....
        """,
    )

    /** A large and a small soap bubble on either side of the head. */
    private val RisingBubbles = Prop(
        left = 1,
        top = 21,
        art = """
            ................................cc.
            ...............................cnnc
            ...............................cnnc
            ..ccc...........................cc.
            .cnnnc.............................
            cnnnnnc............................
            cnnnnnc............................
            cnnnnnc............................
            .cnnnc.............................
            ..ccc..............................
        """,
    )

    private val SinkingBubble = Prop(left = 6, top = 17, art = SharedProps.SINKING_BUBBLE)

    /** A bamboo shoot in both paws. */
    private val BambooShoot = Prop(
        left = 12,
        top = 32,
        art = """
            ........o........
            .......ogo.......
            ......ogglo......
            ......osbgo......
            .ooo.ossbbdo.ooo.
            okkkoobbsddookkko
            okkkosssbbddokkko
            .oooobbbsdddoooo.
            .....ooooooo.....
        """,
    )

    private val ShootCrumbs = Prop(left = 5, top = 31, art = SharedProps.SHOOT_CRUMBS)

    /** A slice of watermelon in both paws. */
    private val Watermelon = Prop(
        left = 9,
        top = 32,
        art = """
            ...ooooo.......ooooo...
            ...olhffo.....offhlo...
            ...olhfffooooofffhlo...
            ....olhffofffoffhlo....
            .ooo.olhhfffffhhlo.ooo.
            okkko.oglhhhhhlgo.okkko
            okkko..ooooooooo..okkko
            .ooo...............ooo.
        """,
    )

    private val SeedsRight = Prop(left = 32, top = 25, art = SharedProps.SEEDS_RIGHT)

    private val SeedLeft = Prop(left = 4, top = 27, art = SharedProps.SEED_LEFT)

    /** A roasted sweet potato in both paws, half peeled. */
    private val SweetPotato = Prop(
        left = 13,
        top = 32,
        art = """
            ......ooo......
            .....oyyyo.....
            ....oyyhyyo....
            ...oryyryyro...
            .ooorryrryrooo.
            okkkorfrrrokkko
            okkkoorrrookkko
            .ooo..ooo..ooo.
        """,
    )

    private val PotatoSteam = Prop(left = 4, top = 23, art = SharedProps.POTATO_STEAM)

    /** An ice pop in both paws. */
    private val IcePop = Prop(
        left = 13,
        top = 32,
        art = """
            ....ooooo......
            ....oncccoo....
            ....oncccco....
            ....onccwwo....
            .oooonccwwoooo.
            okkkoccwwwokkko
            okkkoooooookkko
            .ooo..obo..ooo.
            ......ooo......
        """,
    )

    private val Frost = Prop(left = 0, top = 22, art = SharedProps.FROST)

    private val Shivers = Prop(left = 6, top = 28, art = SharedProps.SHIVERS)

    private val StrawberryCake = Prop(left = 12, top = 34, art = SharedProps.SMALL_STRAWBERRY_CAKE)

    private val BigHeart = Prop(left = -3, top = 23, art = SharedProps.BIG_HEART)

    private val SmallHeart = Prop(left = 35, top = 24, art = SharedProps.SMALL_HEART)

    override val scenes = mapOf(
        KongiAct.Read to ActScene(
            lift = 3,
            things = listOf(Thing(Book)),
        ),
        KongiAct.Drink to ActScene(
            lift = 3,
            things = listOf(Thing(Glass)),
        ),
        KongiAct.Exercise to ActScene(
            arms = Arms.Both,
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
            lift = 4,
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
            lift = 3,
            things = listOf(
                Thing(BambooShoot),
                Thing(ShootCrumbs, stepY = 1),
            ),
        ),
        KongiAct.EatWatermelon to ActScene(
            lift = 3,
            things = listOf(
                Thing(Watermelon),
                Thing(SeedsRight, stepX = 1, stepY = -1),
                Thing(SeedLeft, stepX = -1, stepY = -1),
            ),
        ),
        KongiAct.EatSweetPotato to ActScene(
            lift = 3,
            things = listOf(
                Thing(SweetPotato),
                Thing(PotatoSteam, stepY = -1),
            ),
        ),
        KongiAct.EatIcePop to ActScene(
            lift = 3,
            things = listOf(
                Thing(IcePop),
                Thing(Frost, stepY = 1),
                Thing(Shivers, stepY = -1),
            ),
        ),
        KongiAct.EatStrawberryCake to ActScene(
            lift = 3,
            things = listOf(
                Thing(StrawberryCake),
                Thing(BigHeart, stepY = -1),
                Thing(SmallHeart, stepY = 1),
            ),
        ),
    )
}
