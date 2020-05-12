import React, {FC, Component, useState} from 'react';
import {dispatchToProps, stateToProps, StoreProps} from "../../store/appStore";
import {RouteComponentProps, withRouter} from "react-router";
import {connect} from "react-redux";
import './Homepage.css'
import { Carousel } from 'react-bootstrap';

import pegadasEspichel from "../../assets/pegadasEspichel.jpg"
import CaboSardao from "../../assets/CaboSardao.jpg"
import arrabida from "../../assets/arrabida.jpg"
import pedraParideira from "../../assets/pedraParideira.jpg"
import douro from "../../assets/douro.jpg"


export interface ISlides{
    indicator: boolean;
    interval: number;
    controls: boolean;
    fade: boolean;
    loop: boolean;
}


interface IProps extends RouteComponentProps<any>, StoreProps {
}

const Homepage: FC<IProps> = (props) => {


       const [slides, setSlides] = useState<ISlides>({
            indicator: true,
            interval: 8000,
            controls: false,
            fade: true,
            loop: true
        }
       )


    return (
        <div className='wallpaper-wrapper'>
            <Carousel  indicators={slides.indicator} interval={slides.interval}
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
        </div>
    )
}

export default connect(stateToProps, dispatchToProps)(withRouter(Homepage))
