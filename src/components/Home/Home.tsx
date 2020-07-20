import React, {FC, useRef, useState} from 'react';
import {RouteComponentProps, withRouter} from "react-router";
import {IdiomProps, idiomToProps} from "../../store/appStore";
import {connect} from "react-redux";
import './Home.css'
import {Collapse} from "@material-ui/core";
import Project from "./Project/Project";
import Team from "./Team/Team";
import Tech from "./Tech/Tech";

interface IProps extends RouteComponentProps<any>, IdiomProps {
}

const Home: FC<IProps> = (props) => {

    const teamRef = useRef(null)
    const techRef = useRef(null)
    const [collapse, setCollapse] = useState<boolean[]>([false, false])

    const go = (ref: any, index: number) => {
        ref.current.scrollIntoView({behavior: 'smooth', block: 'start'})
        let vars: boolean[] = [...collapse]
        vars[index] = !vars[index]
        setCollapse(vars)
    }

    return (
        <div className='home-wrapper'>
            <div className='nav-bar-wrapper'>
                <p onClick={() => go(teamRef, 0)}>{props.idiom.home.team}</p>
                <p onClick={() => go(techRef, 1)}>{props.idiom.home.tech}</p>
            </div>
            <Project {...props}/>
            <Collapse ref={teamRef} in={collapse[0]}>
                <Team/>
            </Collapse>
            <Collapse ref={techRef} in={collapse[1]}>
                <Tech/>
            </Collapse>
        </div>
    )
}

export default connect(idiomToProps)(withRouter(Home))
  