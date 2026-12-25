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

/** The acts of [KongiStage.Grown]; see [StageActs]. */
internal object GrownActs : StageActs {
    override val bodyWithoutArms = Layer(
        top = 11,
        art = """
            ........ooooo.....oooo.....ooooo........
            .......okkkkkooooonnnnoooookkkkko.......
            .......okooooonnnnnnnnnnnaoooooko.......
            .......okoooonnnnnnnnnnnnnnooooko.......
            .......okoonnnnnnnnnnnnnnnnnaooko.......
            ........oonnnnnnnnnnnnnnnnnnnaoo........
            .........onnnnnnnnnnnnnnnnnnnao.........
            ........onnnnnnnnnnnnnnnnnnnnnao........
            ........onnnnnnnnnnnnnnnnnnnnnao........
            ........onnnnnnnnnnnnnnnnnnnnnao........
            ........onnnnnnnnnnnnnnnnnnnnnao........
            ........onnnnnnnnnnnnnnnnnnnnnao........
            ........onnnnnnnnnnnnnnnnnnnnnao........
            ........oannnnnnnnnnnnnnnnnnnnao........
            .........onnnnnnnnnnnnnnnnnnnao.........
            ..........onnnnnnnnnnnnnnnnnao..........
            ..........oaannnnnnnnnnnnnnaao..........
            ...........ooaannnnnnnnnnaaoo...........
            ............oooaaaaaaaaaaooo............
            ...........onnnoooooooooonnao...........
            ...........onnnnnnnnnnnnnnnao...........
            ..........onnnnnnnnnnnnnnnnnao..........
            ...........onnnnnnnnnnnnnnnao...........
            ...........ooooonnnnnnnnooooo...........
            ..........okkkkkonnnnnnokkkkko..........
            ..........okppoooaaaaaaoooppko..........
            ..........okppooooooooooooppko..........
            ...........oooo..........oooo...........
        """,
    )

    private val Book = Prop(left = 8, top = 23, art = SharedProps.BOOK)

    /** A glass of water in both paws, and a bottle of water beside Kongi. */
    private val Glass = Prop(
        left = 9,
        top = 23,
        art = """
            ......ooooooooooo...................
            ......onnnnnnnnno............oooo...
            ......onnnnnnnnno............oWWo...
            ......occccccccco............oooo...
            ...ooooownwwwwWoooo..........onno...
            .ookkkoownwwwwWokkkoo.......onnnno..
            okkkkkoownwwwwWokkkkko.....onnnnnno.
            okkkkko.owwwwWookkkkko....onnnnnnnno
            okkkoo..ooooooo.ookkko....occcccccco
            oooo..............oooo....ownwwwwwWo
            ..........................ownwwwwwWo
            ..........................ownwwwwwWo
            ..........................ownwwwwwWo
            ..........................ownwwwwwWo
            ..........................ownwwwwwWo
            ..........................owwwwwwwWo
            ...........................oooooooo.
        """,
    )

    /** Both arms, stretched up. */
    private val RaisedArms = Prop(
        left = 1,
        top = 5,
        art = """
            okoooo.........................ooooko
            .okoooo.......................ooooko.
            .okoooo.......................ooooko.
            ..okoooo.....................ooooko..
            ..okoooo.....................ooooko..
            ..okoooo.....................ooooko..
            ...okoooo...................ooooko...
            ...okoooo...................ooooko...
            ...okoooo...................ooooko...
            ....okoooo.................ooooko....
            ....okoooo.................ooooko....
            .....okoooo...............ooooko.....
            .....okoooo...............ooooko.....
            .....okoooo...............ooooko.....
            ......okoooo.............ooooko......
            ......okoooo.............ooooko......
            ......okoooo.............ooooko......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
            .......okoooo...........ooooko.......
        """,
    )

    private val Barbell = Prop(left = -8, top = 0, art = SharedProps.BARBELL)

    /** A red kerchief around the head and a broom of twigs in the right paw, sweeping up dust. */
    private val Broom = Prop(
        left = 9,
        top = 7,
        art = """
            ........................obbo.........................
            ........................obbo.........................
            ........................obbo.........................
            ......oooooooooo........obbo.........................
            ....ooffffffffffoo......obbo.........................
            ..ooffffffffffffffoo..oo.obbo........................
            .offffffffffffffffffooffoobbo........................
            offffffffffffffffffffofffobbo........................
            offffffffffffffffffffooofobbo........................
            offfhfffhffffhfffhfffo..oobbo........................
            oooooooooooooooooooooo....obbo.......................
            ..........................obbo.......................
            ..........................obbo.......................
            ..........................obbo.......................
            ..........................obbo.......................
            .........................oooobo......................
            ........................okkkobo......................
            ......................ookkkkobo......................
            .....................okkkkkkobo......................
            ....................okkkkkoobbo......................
            ..................ookkkkko..obbo..........nn.........
            .................okkkkkko...obbo.....................
            .................okkkkoo....obbo.......nn............
            .................okkko....oooooo.....................
            .................oooo....orrrrrro....................
            .........................oooooooo....................
            ........................oyysyysyyo...................
            .......................oyysyyysyyyo..................
            .......................oysyyysyyysyo...............nn
            ......................oyysyyysyyysyyo................
            ......................oysyyyysyyyysyo................
            ......................oyo.oyo.oyo.oyo................
            .......................o...o...o...o..nn.............
            .................................................nn..
        """,
    )

    private val Litter = Prop(left = 49, top = 31, art = SharedProps.LITTER)

    private val Desk = Prop(left = 1, top = 17, art = SharedProps.DESK)

    /** The band of the headphones, around the back of the head. */
    private val Headband = Prop(
        left = 5,
        top = 9,
        art = """
            ..........oooooooooo..........
            ........ooffffffffffoo........
            ......oofffoooooooofffoo......
            .....offooo........oooffo.....
            ...ooffo..............offoo...
            ...offo................offo...
            ..offo..................offo..
            .offo....................offo.
            .ofo......................ofo.
            .ofo......................ofo.
            ofo........................ofo
            ofo........................ofo
            ofo........................ofo
            ooo........................ooo
        """,
    )

    /** The headphones, a cup on each ear. */
    private val Headphones = Prop(
        left = 4,
        top = 17,
        art = """
            ..oo........................oo..
            .offo......................offo.
            orfffo....................offfro
            orfffo....................offfro
            orfffo....................offfro
            orfffo....................offfro
            orfffo....................offfro
            orfffo....................offfro
            orfffo....................offfro
            orfffo....................offfro
            .offo......................offo.
            ..oo........................oo..
        """,
    )

    private val BigNote = Prop(left = 37, top = 11, art = SharedProps.BIG_NOTE)

    private val SmallNote = Prop(left = -3, top = 10, art = SharedProps.SMALL_NOTE)

    private val Toothbrush = Prop(left = 13, top = 24, art = SharedProps.TOOTHBRUSH)

    private val RisingBubbles = Prop(left = -1, top = 10, art = SharedProps.RISING_BUBBLES)

    private val SinkingBubble = Prop(left = 3, top = 4, art = SharedProps.SINKING_BUBBLE)

    private val BambooShoot = Prop(left = 9, top = 25, art = SharedProps.BAMBOO_SHOOT)

    /** Crumbs of the bamboo shoot, flying off. */
    private val ShootCrumbs = Prop(
        left = 2,
        top = 24,
        art = """
            ..................................oo....
            .................................olo....
            .oo..............................oo.....
            olo.....................................
            oo......................................
            ......................................oo
            .....................................olo
            .....................................oo.
        """,
    )

    private val Watermelon = Prop(left = 9, top = 25, art = SharedProps.WATERMELON)

    private val SeedsRight = Prop(left = 35, top = 18, art = SharedProps.SEEDS_RIGHT)

    private val SeedLeft = Prop(left = 1, top = 20, art = SharedProps.SEED_LEFT)

    private val SweetPotato = Prop(left = 9, top = 25, art = SharedProps.SWEET_POTATO)

    /** Steam on either side of the head. */
    private val PotatoSteam = Prop(
        left = 1,
        top = 16,
        art = """
            .an................................an.
            an................................an..
            an................................an..
            .an................................an.
            ..an................................an
            ..an................................an
            .an................................an.
        """,
    )

    private val IcePop = Prop(left = 9, top = 25, art = SharedProps.ICE_POP)

    /** A snowflake and a glint on either side of the head. */
    private val Frost = Prop(
        left = -3,
        top = 11,
        art = """
            ...........................................w.
            ..w.......................................wcw
            w.w.w......................................w.
            .wcw.........................................
            w.w.w........................................
            ..w..........................................
        """,
    )

    /** Wavy lines on either side of a shivering head. */
    private val Shivers = Prop(
        left = 3,
        top = 21,
        art = """
            w.................................w
            .w...............................w.
            w.................................w
            .w...............................w.
            w.................................w
        """,
    )

    private val StrawberryCake = Prop(left = 9, top = 27, art = SharedProps.STRAWBERRY_CAKE)

    private val BigHeart = Prop(left = -6, top = 12, art = SharedProps.BIG_HEART)

    private val SmallHeart = Prop(left = 38, top = 13, art = SharedProps.SMALL_HEART)

    override val scenes = mapOf(
        KongiAct.Read to ActScene(
            things = listOf(Thing(Book)),
        ),
        KongiAct.Drink to ActScene(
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
            things = listOf(
                Thing(BambooShoot),
                Thing(ShootCrumbs, stepY = 1),
            ),
        ),
        KongiAct.EatWatermelon to ActScene(
            things = listOf(
                Thing(Watermelon),
                Thing(SeedsRight, stepX = 1, stepY = -1),
                Thing(SeedLeft, stepX = -1, stepY = -1),
            ),
        ),
        KongiAct.EatSweetPotato to ActScene(
            things = listOf(
                Thing(SweetPotato),
                Thing(PotatoSteam, stepY = -1),
            ),
        ),
        KongiAct.EatIcePop to ActScene(
            things = listOf(
                Thing(IcePop),
                Thing(Frost, stepY = 1),
                Thing(Shivers, stepY = -1),
            ),
        ),
        KongiAct.EatStrawberryCake to ActScene(
            things = listOf(
                Thing(StrawberryCake),
                Thing(BigHeart, stepY = -1),
                Thing(SmallHeart, stepY = 1),
            ),
        ),
    )
}
