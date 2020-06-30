import React, {FC, useEffect, useState} from 'react';
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import {connect} from "react-redux";
import './Homepage.css'
import {Animated} from 'react-animated-css'

import pegadasEspichel from "../../assets/pegadasEspichel.jpg"
import CaboSardao from "../../assets/CaboSardao.jpg"
import arrabida from "../../assets/arrabida.jpg"
import pedraParideira from "../../assets/pedraParideira.jpg"
import douro from "../../assets/douro.jpg"
import {AiOutlineArrowLeft, AiOutlineArrowRight, MdKeyboardArrowLeft, MdKeyboardArrowRight} from "react-icons/all";


export interface ISlides {
    indicator: boolean;
    interval: number;
    controls: boolean;
    fade: boolean;
    loop: boolean;
}


interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Homepage: FC<IProps> = (props) => {


    const imgs = [arrabida, CaboSardao, pegadasEspichel, pedraParideira, douro]
    const [index, setIndex] = useState<number>(0)
    const [visible, setVisible] = useState<boolean>(true)
    const [selected, setSelected] = useState<number>(-1)

    /*
    <Carousel indicators={slides.indicator} interval={slides.interval}
                      controls={slides.controls} fade={slides.fade} wrap={slides.loop} className="debugme">
                <Carousel.Item>
                    <div className='container-slides'>
                        <img src={arrabida} className='background-slide' alt='kximage'/>
                    </div>
                    <Carousel.Caption className='slide-text'>
                        <div>
                            <h3 className='text1'>{props.idiom.homepage.slide1}</h3>
                            <span className='text2'>{props.idiom.homepage.slide1Text}</span>
                        </div>
                    </Carousel.Caption>
                </Carousel.Item>
                <Carousel.Item>
                    <div className='container-slides'>
                        <img src={CaboSardao} className='background-slide' alt='kximage'/>
                    </div>
                    <Carousel.Caption className='slide-text'>
                        <div>
                            <h3 className='text1'>{props.idiom.homepage.slide2}</h3>
                            <span className='text2'>{props.idiom.homepage.slide2Text}</span>
                        </div>
                    </Carousel.Caption>
                </Carousel.Item>
                <Carousel.Item>
                    <div className='container-slides'>
                        <img src={pegadasEspichel} className='background-slide' alt='kximage'/>
                    </div>
                    <Carousel.Caption className='slide-text'>
                        <div>
                            <h3 className='text1'>{props.idiom.homepage.slide3}</h3>
                            <span className='text2'>{props.idiom.homepage.slide3Text}</span>
                        </div>
                    </Carousel.Caption>
                </Carousel.Item>
                <Carousel.Item>
                    <div className='container-slides'>
                        <img src={pedraParideira} className='background-slide' alt='kximage'/>
                    </div>
                    <Carousel.Caption className='slide-text'>
                        <div>
                            <h3 className='text1'>{props.idiom.homepage.slide4}</h3>
                            <span className='text2'>{props.idiom.homepage.slide4Text}</span>
                        </div>
                    </Carousel.Caption>
                </Carousel.Item>
                <Carousel.Item>
                    <div className='container-slides'>
                        <img src={douro} className='background-slide' alt='kximage'/>
                    </div>
                    <Carousel.Caption className='slide-text'>
                        <div>
                            <h3 className='text1'>{props.idiom.homepage.slide5}</h3>
                            <span className='text2'>{props.idiom.homepage.slide5Text}</span>
                        </div>
                    </Carousel.Caption>
                </Carousel.Item>
            </Carousel>
     */


    const leftClick = () => {
        setSelected((index + imgs.length - 1) % imgs.length)
        setVisible(false)
    }

    const rightClick = () => {
        setSelected((index + 1) % imgs.length)
        setVisible(false)
    }

    const swap = () => {
        setIndex(selected)
        setVisible(true)
    }

    const select = (index: number) => {
        setSelected(index)
        setVisible(false)
    }

    useEffect(() => {
        setSelected(-1)
    }, [index])

    useEffect(() => {
        if(selected !== -1)
            setTimeout(() => swap(), 800)
    }, [selected])

    return (
            <Animated className='wallpaper-wrapper' animationIn="fadeIn" animationInDuration={800} animationOutDuration={800} animationOut="fadeOut" isVisible={visible}>
                <div style={{width: '100%', height: '100%'}}>
                    <img src={imgs[index]} style={{width: '100%', height: '100%'}}/>
                    <span onClick={leftClick} className='left-arrow-wrapper'><MdKeyboardArrowLeft/></span>
                    <span onClick={rightClick} className='right-arrow-wrapper'><MdKeyboardArrowRight/></span>
                    <span className='img-title-wrapper'>{props.idiom.homepage.slideTitle[index]}</span>
                    <span className='img-description-wrapper'>{props.idiom.homepage.slideText[index]}</span>
                    <div className='flex-wrapper'>
                        {imgs.map((i, index) => <div onClick={() => select(index)}/>)}
                    </div>
                </div>
            </Animated>
    )
}

export default connect(stateToProps, dispatchToProps)(withRouter(Homepage))
